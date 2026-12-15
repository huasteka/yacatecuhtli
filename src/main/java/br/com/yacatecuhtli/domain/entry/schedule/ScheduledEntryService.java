package br.com.yacatecuhtli.domain.entry.schedule;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.yacatecuhtli.core.service.AbstractService;
import br.com.yacatecuhtli.domain.entry.EntryType;
import br.com.yacatecuhtli.domain.entry.calculator.EntryCalculator;

@Service
public class ScheduledEntryService extends AbstractService {

    private ScheduledEntryValidator scheduledEntryValidator;

    private ScheduledEntryRepository scheduledEntryRepository;

    private ScheduledEntryConverter scheduledEntryConverter;

    @Autowired
    public ScheduledEntryService(
    		ScheduledEntryValidator scheduledEntryValidator,
			ScheduledEntryRepository scheduledEntryRepository, 
			ScheduledEntryConverter scheduledEntryConverter
	) {
		this.scheduledEntryValidator = scheduledEntryValidator;
		this.scheduledEntryRepository = scheduledEntryRepository;
		this.scheduledEntryConverter = scheduledEntryConverter;
	}

	@Transactional
    public ScheduledEntryJson scheduleEntry(ScheduledEntryJson scheduledEntry, EntryType type) {
        // the type comes from the endpoint, so set it before it gets validated
        if (scheduledEntry.getEntry() != null) {
            scheduledEntry.getEntry().setType(type);
        }
        scheduledEntryValidator.validate(scheduledEntry);
        ScheduledEntry scheduled = scheduledEntryConverter.convert(scheduledEntry);
        EntryCalculator.priceNewEntry(scheduled.getEntry());
        return scheduledEntryRepository.save(scheduled).toJson();
    }

}
