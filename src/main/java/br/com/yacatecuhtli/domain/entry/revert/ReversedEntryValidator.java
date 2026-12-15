package br.com.yacatecuhtli.domain.entry.revert;

import br.com.yacatecuhtli.core.exception.BusinessRuleException;
import br.com.yacatecuhtli.core.validator.VoidValidator;
import br.com.yacatecuhtli.domain.entry.Entry;
import br.com.yacatecuhtli.domain.entry.EntryRepository;
import br.com.yacatecuhtli.domain.entry.schedule.ScheduledEntryRepository;
import br.com.yacatecuhtli.domain.entry.transfer.TransferredEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReversedEntryValidator extends VoidValidator<EntryReversalJson> {

	protected EntryRepository entryRepository;

    protected ReversedEntryRepository reversedEntryRepository;

    protected ScheduledEntryRepository scheduledEntryRepository;

    protected TransferredEntryRepository transferredEntryRepository;

    @Autowired
    public ReversedEntryValidator(EntryRepository entryRepository, ReversedEntryRepository reversedEntryRepository,
            ScheduledEntryRepository scheduledEntryRepository, TransferredEntryRepository transferredEntryRepository) {
        this.scheduledEntryRepository = scheduledEntryRepository;
        this.transferredEntryRepository = transferredEntryRepository;
		this.entryRepository = entryRepository;
		this.reversedEntryRepository = reversedEntryRepository;
	}

	@Override
    public void executeValidation(EntryReversalJson entryReversal) throws BusinessRuleException {
        BusinessRuleException exception = new BusinessRuleException();
        ensureThatEntryExists(exception, entryReversal.getEntryId());
        exception.throwException();
    }

    private void ensureThatEntryExists(BusinessRuleException exception, Integer reverseEntryId) {
        Entry toReverse = entryRepository.findById(reverseEntryId).orElse(null);
        if (toReverse == null) {
            exception.addMessage(ReversedEntryMessageCode.REVERSED_ENTRY_ENTRY_DOES_NOT_EXISTS);
        } else {
            ensureThatEntryWasNotReversed(exception, reverseEntryId);
            ensureThatEntryCanBeReversed(exception, toReverse);
        }
    }

    private void ensureThatEntryWasNotReversed(BusinessRuleException exception, Integer reverseEntryId) {
        ReversedEntry isReversed = reversedEntryRepository.findByReverseId(reverseEntryId);
        if (isReversed != null) {
            exception.addMessage(ReversedEntryMessageCode.REVERSED_ENTRY_ENTRY_CANNOT_BE_REVERSED);
        }
    }

    private void ensureThatEntryCanBeReversed(BusinessRuleException exception, Entry entry) {
        // the entry a reversal creates has this date too, so it cannot be reversed back
        if (entry.getReversedAt() != null) {
            exception.addMessage(ReversedEntryMessageCode.REVERSED_ENTRY_ENTRY_CANNOT_BE_REVERSED);
        }
        // reversing one half of a transfer would create or destroy money
        if (transferredEntryRepository.existsBySourceIdOrTargetId(entry.getId(), entry.getId())) {
            exception.addMessage(ReversedEntryMessageCode.REVERSED_ENTRY_ENTRY_IS_TRANSFER);
        }
        // a scheduled entry has not touched the balance until it is executed
        if (entry.getExecutedAt() == null && scheduledEntryRepository.existsByEntryId(entry.getId())) {
            exception.addMessage(ReversedEntryMessageCode.REVERSED_ENTRY_ENTRY_NOT_EXECUTED);
        }
    }

}
