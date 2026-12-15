package br.com.yacatecuhtli.domain.entry.execute;

import br.com.yacatecuhtli.domain.account.balance.AbstractAccountBalanceServiceTests;
import br.com.yacatecuhtli.domain.entry.Entry;
import br.com.yacatecuhtli.domain.entry.schedule.ScheduledEntry;
import br.com.yacatecuhtli.template.ExecuteEntryTemplateLoader;
import br.com.yacatecuhtli.template.ScheduledEntryTemplateLoader;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@Import({ExecuteEntryValidator.class, ExecuteEntryService.class})
public class ExecuteEntryBalanceTests extends AbstractAccountBalanceServiceTests {

    @Autowired
    private ExecuteEntryService executeEntryService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    // Without the test transaction, so the service has to commit by itself
    @Test
    @DirtiesContext
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void shouldSaveExecutionAndMoveBalance() {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        ScheduledEntry scheduled = transaction.execute(status ->
                createPersistedObject(ScheduledEntry.class, ScheduledEntryTemplateLoader.VALID_SCHEDULED_ENTRY_TEMPLATE));

        EntryExecutionJson json = createObject(EntryExecutionJson.class, ExecuteEntryTemplateLoader.VALID_EXECUTED_ENTRY_TEMPLATE);
        json.setEntryId(scheduled.getEntry().getId());
        json.setBudgetCategoryId(scheduled.getCategory().getId());
        executeEntryService.executeEntry(json);

        transaction.executeWithoutResult(status -> {
            Entry executed = getObject(Entry.class, json.getEntryId());
            assertNotNull(executed.getExecutedAt(), "the execution was not saved");

            LocalDate now = LocalDate.now();
            assertNotNull(accountBalanceService.findByAccount(executed.getAccount(), now.getYear(), now.getMonthValue()),
                    "the balance did not move");
            assertEquals(0, executed.getNetValue().abs().compareTo(accountBalanceService
                    .findByAccount(executed.getAccount(), now.getYear(), now.getMonthValue()).getBalance().abs()));
        });
    }

}
