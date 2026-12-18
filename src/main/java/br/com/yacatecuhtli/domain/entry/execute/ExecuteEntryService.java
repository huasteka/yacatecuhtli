package br.com.yacatecuhtli.domain.entry.execute;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.yacatecuhtli.core.service.AbstractService;
import br.com.yacatecuhtli.core.service.DateService;
import br.com.yacatecuhtli.domain.account.balance.AccountBalanceService;
import br.com.yacatecuhtli.domain.budget.category.BudgetCategoryRepository;
import br.com.yacatecuhtli.domain.entry.Entry;
import br.com.yacatecuhtli.domain.entry.EntryJson;
import br.com.yacatecuhtli.domain.entry.EntryRepository;
import br.com.yacatecuhtli.domain.entry.calculator.CalculatedEntry;
import br.com.yacatecuhtli.security.CurrentUser;

@Service
public class ExecuteEntryService extends AbstractService {

    protected ExecuteEntryValidator executeEntryValidator;

    protected EntryRepository entryRepository;

    protected BudgetCategoryRepository budgetCategoryRepository;

    protected DateService dateService;

    protected AccountBalanceService accountBalanceService;

    @Autowired
    public ExecuteEntryService(
    		ExecuteEntryValidator executeEntryValidator, 
    		EntryRepository entryRepository,
			BudgetCategoryRepository budgetCategoryRepository, 
			DateService dateService,
            AccountBalanceService accountBalanceService
	) {
        this.accountBalanceService = accountBalanceService;
		this.executeEntryValidator = executeEntryValidator;
		this.entryRepository = entryRepository;
		this.budgetCategoryRepository = budgetCategoryRepository;
		this.dateService = dateService;
	}

    // overrides the read-only transaction inherited from AbstractService
    @Transactional
    public EntryJson executeEntry(EntryExecutionJson entryExecution) {
        CalculatedEntry calculatedEntry = executeEntryValidator.validate(entryExecution);
        Entry entry = entryRepository.findById(calculatedEntry.getEntryId()).orElse(null);
        calculatedEntry.updateEntry(entry);
        if (entryExecution.getBudgetCategoryId() != null) {
            entry.setCategory(budgetCategoryRepository.findById(entryExecution.getBudgetCategoryId()).orElse(null));
        }
        entry.setExecutedAt(Optional.ofNullable(entryExecution.getExecuteAt()).orElse(dateService.getNow()));
        entry.setExecutedBy(CurrentUser.id());
        entryRepository.save(entry);
        accountBalanceService.performOperation(entry);
        return entry.toJson();
    }

}
