package br.com.yacatecuhtli.domain.entry.execute;

import org.springframework.context.annotation.Import;
import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.domain.account.balance.AbstractAccountBalanceServiceTests;
import br.com.yacatecuhtli.domain.budget.category.BudgetCategory;
import br.com.yacatecuhtli.domain.entry.Entry;
import br.com.yacatecuhtli.template.BudgetCategoryTemplateLoader;
import br.com.yacatecuhtli.template.EntryTemplateLoader;
import br.com.yacatecuhtli.template.ExecuteEntryTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;

@DataJpaTest
@Import({ExecuteEntryValidator.class, ExecuteEntryService.class})
public class ExecuteEntryServiceTests extends AbstractAccountBalanceServiceTests {

    @MockitoSpyBean
    protected ExecuteEntryValidator executeEntryValidator;

    @MockitoSpyBean
    protected ExecuteEntryService executeEntryService;

    @Test
    public void shouldExecuteEntry() {
        Entry entry = createPersistedObject(Entry.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
        BudgetCategory budgetCategory = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE);

        EntryExecutionJson json = createObject(EntryExecutionJson.class, ExecuteEntryTemplateLoader.VALID_EXECUTED_ENTRY_TEMPLATE);
        json.setBudgetCategoryId(budgetCategory.getId());

        Integer entryId = entry.getId();
        json.setEntryId(entryId);
        executeEntryService.executeEntry(json);

        Entry executed = getObject(Entry.class, entryId);
        MatcherAssert.assertThat(executed.getExecutedAt(), Matchers.notNullValue());
        MatcherAssert.assertThat(executed.getCategory().getId(), Matchers.equalTo(json.getBudgetCategoryId()));
        MatcherAssert.assertThat(executed.getAddition(), Matchers.equalTo(json.getAddition()));
        MatcherAssert.assertThat(executed.getDiscount(), Matchers.equalTo(json.getDiscount()));
        MatcherAssert.assertThat(executed.getNetValue(), Matchers.greaterThan(BigDecimal.ZERO));
    }

}
