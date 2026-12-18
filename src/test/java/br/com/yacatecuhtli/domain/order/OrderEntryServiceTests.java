package br.com.yacatecuhtli.domain.order;

import br.com.yacatecuhtli.domain.account.Account;
import br.com.yacatecuhtli.domain.account.balance.AbstractAccountBalanceServiceTests;
import br.com.yacatecuhtli.domain.entry.Entry;
import br.com.yacatecuhtli.domain.entry.EntryConverter;
import br.com.yacatecuhtli.domain.entry.EntryRepository;
import br.com.yacatecuhtli.domain.entry.EntryService;
import br.com.yacatecuhtli.domain.entry.EntryType;
import br.com.yacatecuhtli.domain.entry.EntryValidator;
import br.com.yacatecuhtli.domain.entry.revert.EntryReversalConverter;
import br.com.yacatecuhtli.domain.entry.revert.ReversedEntryService;
import br.com.yacatecuhtli.domain.entry.revert.ReversedEntryValidator;
import br.com.yacatecuhtli.domain.payment.PaymentType;
import br.com.yacatecuhtli.template.PaymentTypeTemplateLoader;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@Import({EntryValidator.class, EntryConverter.class, EntryService.class, ReversedEntryValidator.class,
        EntryReversalConverter.class, ReversedEntryService.class, OrderEntryService.class})
public class OrderEntryServiceTests extends AbstractAccountBalanceServiceTests {

    @Autowired
    private OrderEntryService orderEntryService;

    @Autowired
    private EntryRepository entryRepository;

    @Test
    public void shouldReceiveASaleOnceAndRefundItWhenCanceled() {
        PaymentType paymentType = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
        OrderMessage created = order("sale", "created", 3, paymentType);

        orderEntryService.handle(created);
        orderEntryService.handle(created);

        Entry receipt = entryRepository.findBySourceKey("sale:1:created").orElseThrow();
        assertEquals(1, entryRepository.count());
        assertEquals(EntryType.DEPOSIT, receipt.getType());
        assertEquals(3, receipt.getUserId());
        assertEquals(paymentType.getPaymentAccount().getId(), receipt.getAccount().getId());

        OrderMessage canceled = order("sale", "canceled", 4, paymentType);
        orderEntryService.handle(canceled);
        orderEntryService.handle(canceled);

        Entry refund = entryRepository.findBySourceKey("sale:1:canceled").orElseThrow();
        assertEquals(2, entryRepository.count());
        assertEquals(EntryType.WITHDRAW, refund.getType());
        assertEquals(4, refund.getUserId());
        assertEquals(3, receipt.getUserId());
        assertEquals(0, balanceOf(receipt.getAccount()).compareTo(BigDecimal.ZERO));
    }

    @Test
    public void shouldPayAPurchase() {
        PaymentType paymentType = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);

        orderEntryService.handle(order("purchase", "created", 3, paymentType));

        Entry payment = entryRepository.findBySourceKey("purchase:1:created").orElseThrow();
        assertEquals(EntryType.WITHDRAW, payment.getType());
        assertEquals(0, balanceOf(payment.getAccount()).compareTo(payment.getNetValue().negate()));
    }

    @Test
    public void shouldRefuseToCancelWhatItNeverRecorded() {
        OrderMessage canceled = new OrderMessage("sale", "canceled", 9, null, 1, null, null, null);

        assertThrows(IllegalStateException.class, () -> orderEntryService.handle(canceled));
    }

    private OrderMessage order(String type, String action, Integer userId, PaymentType paymentType) {
        return new OrderMessage(type, action, 1, "O-1", userId, paymentType.getId(), new BigDecimal("100.00"), BigDecimal.ONE);
    }

    private BigDecimal balanceOf(Account account) {
        LocalDate now = LocalDate.now();
        return accountBalanceService.findByAccount(account, now.getYear(), now.getMonthValue()).getBalance();
    }

}
