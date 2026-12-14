package br.com.yacatecuhtli.domain.entry.schedule;

import org.springframework.context.annotation.Import;
import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.domain.account.Account;
import br.com.yacatecuhtli.domain.account.balance.AbstractAccountBalanceServiceTests;
import br.com.yacatecuhtli.domain.budget.category.BudgetCategory;
import br.com.yacatecuhtli.domain.entry.EntryConverter;
import br.com.yacatecuhtli.domain.entry.EntryJson;
import br.com.yacatecuhtli.domain.entry.EntryType;
import br.com.yacatecuhtli.domain.entry.EntryValidator;
import br.com.yacatecuhtli.domain.payment.PaymentType;
import br.com.yacatecuhtli.template.BudgetCategoryTemplateLoader;
import br.com.yacatecuhtli.template.EntryTemplateLoader;
import br.com.yacatecuhtli.template.PaymentTypeTemplateLoader;
import br.com.yacatecuhtli.template.ScheduledEntryTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@DataJpaTest
@Import({ScheduledEntryValidator.class, EntryConverter.class, EntryValidator.class, ScheduledEntryConverter.class, ScheduledEntryService.class})
public class ScheduledEntryServiceTests extends AbstractAccountBalanceServiceTests {

    @MockitoSpyBean
    protected ScheduledEntryValidator scheduledEntryValidator;

    @MockitoSpyBean
    protected EntryConverter entryConverter;

    @MockitoSpyBean
    protected EntryValidator entryValidator;

    @MockitoSpyBean
    protected ScheduledEntryConverter scheduledEntryConverter;

    @MockitoSpyBean
    protected ScheduledEntryService scheduledEntryService;

    @Test
    public void shouldScheduleDepositEntry() {
        doScheduleEntry(EntryType.DEPOSIT);
    }

    @Test
    public void shouldScheduleWithdrawEntry() {
        doScheduleEntry(EntryType.WITHDRAW);
    }

    private void doScheduleEntry(EntryType entryType) {
        Account account = createPersistedObject(Account.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
        PaymentType paymentType = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
        EntryJson entryJson = createObject(EntryJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
        entryJson.setAccount(account.toJson());
        entryJson.setPaymentType(paymentType.toJson());

        BudgetCategory category = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE);
        ScheduledEntryJson scheduledEntryJson = createObject(ScheduledEntryJson.class, ScheduledEntryTemplateLoader.VALID_SCHEDULED_ENTRY_TEMPLATE);
        scheduledEntryJson.setEntry(entryJson);
        scheduledEntryJson.setCategory(category.toJson());

        ScheduledEntryJson savedScheduledEntry = scheduledEntryService.scheduleEntry(scheduledEntryJson, entryType);
        MatcherAssert.assertThat(savedScheduledEntry.getId(), Matchers.notNullValue());
        MatcherAssert.assertThat(savedScheduledEntry.getCategory(), Matchers.equalTo(scheduledEntryJson.getCategory()));
        MatcherAssert.assertThat(savedScheduledEntry.getEntry().getId(), Matchers.notNullValue());
        MatcherAssert.assertThat(savedScheduledEntry.getEntry().getType(), Matchers.equalTo(entryType));
        MatcherAssert.assertThat(savedScheduledEntry.getEntry().getAccount(), Matchers.equalTo(account.toJson()));
        MatcherAssert.assertThat(savedScheduledEntry.getEntry().getPaymentType(), Matchers.equalTo(paymentType.toJson()));
        MatcherAssert.assertThat(savedScheduledEntry.getExecuteAt(), Matchers.equalTo(scheduledEntryJson.getExecuteAt()));
    }

}
