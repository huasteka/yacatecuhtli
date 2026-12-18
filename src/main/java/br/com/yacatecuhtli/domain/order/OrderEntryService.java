package br.com.yacatecuhtli.domain.order;

import br.com.yacatecuhtli.domain.account.AccountJson;
import br.com.yacatecuhtli.domain.entry.Entry;
import br.com.yacatecuhtli.domain.entry.EntryJson;
import br.com.yacatecuhtli.domain.entry.EntryRepository;
import br.com.yacatecuhtli.domain.entry.EntryService;
import br.com.yacatecuhtli.domain.entry.revert.EntryReversalJson;
import br.com.yacatecuhtli.domain.entry.revert.ReversedEntryRepository;
import br.com.yacatecuhtli.domain.entry.revert.ReversedEntryService;
import br.com.yacatecuhtli.domain.payment.PaymentType;
import br.com.yacatecuhtli.domain.payment.PaymentTypeJson;
import br.com.yacatecuhtli.domain.payment.PaymentTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** A sale is received and a purchase is paid; canceling either reverses that entry. */
@Service
public class OrderEntryService {

    private final EntryService entryService;

    private final EntryRepository entryRepository;

    private final ReversedEntryService reversedEntryService;

    private final ReversedEntryRepository reversedEntryRepository;

    private final PaymentTypeRepository paymentTypeRepository;

    public OrderEntryService(
            EntryService entryService,
            EntryRepository entryRepository,
            ReversedEntryService reversedEntryService,
            ReversedEntryRepository reversedEntryRepository,
            PaymentTypeRepository paymentTypeRepository
    ) {
        this.entryService = entryService;
        this.entryRepository = entryRepository;
        this.reversedEntryService = reversedEntryService;
        this.reversedEntryRepository = reversedEntryRepository;
        this.paymentTypeRepository = paymentTypeRepository;
    }

    @Transactional
    public void handle(OrderMessage order) {
        String key = key(order, order.action());
        // the broker may deliver a message again
        if (entryRepository.findBySourceKey(key).isPresent()) {
            return;
        }
        switch (order.action()) {
            case "created" -> record(order, key);
            case "canceled" -> reverse(order, key);
            default -> throw new IllegalArgumentException("Unknown order action: " + order.action());
        }
    }

    private void record(OrderMessage order, String key) {
        PaymentType paymentType = paymentTypeRepository.findById(order.paymentTypeId())
                .orElseThrow(() -> new IllegalStateException("No payment type " + order.paymentTypeId()));
        EntryJson entry = EntryJson.builder()
                .code(order.code())
                .description("Order " + order.code())
                .grossValue(order.grossValue())
                .discount(order.discount())
                .paymentType(PaymentTypeJson.builder().id(paymentType.getId()).build())
                .account(AccountJson.builder().id(paymentType.getPaymentAccount().getId()).build())
                .build();

        EntryJson saved = switch (order.type()) {
            case "sale" -> entryService.deposit(entry);
            case "purchase" -> entryService.withdraw(entry);
            default -> throw new IllegalArgumentException("Unknown order type: " + order.type());
        };
        mark(entryRepository.findById(saved.getId()).orElseThrow(), order, key);
    }

    private void reverse(OrderMessage order, String key) {
        Entry original = entryRepository.findBySourceKey(key(order, "created"))
                .orElseThrow(() -> new IllegalStateException("No entry to reverse for " + key));
        reversedEntryService.reverse(EntryReversalJson.builder().entryId(original.getId()).build());
        mark(reversedEntryRepository.findByReverseId(original.getId()).getReversed(), order, key);
    }

    private void mark(Entry entry, OrderMessage order, String key) {
        entry.setUserId(order.userId());
        entry.setSourceKey(key);
    }

    private static String key(OrderMessage order, String action) {
        return order.type() + ":" + order.id() + ":" + action;
    }

}
