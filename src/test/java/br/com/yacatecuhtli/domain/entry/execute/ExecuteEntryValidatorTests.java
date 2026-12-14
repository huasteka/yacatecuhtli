package br.com.yacatecuhtli.domain.entry.execute;

import org.springframework.context.annotation.Import;
import static org.junit.jupiter.api.Assertions.assertThrows;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import br.com.yacatecuhtli.core.exception.BusinessRuleException;
import br.com.yacatecuhtli.domain.budget.category.BudgetCategory;
import br.com.yacatecuhtli.domain.entry.Entry;
import br.com.yacatecuhtli.template.BudgetCategoryTemplateLoader;
import br.com.yacatecuhtli.template.EntryTemplateLoader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@DataJpaTest
@Import({ExecuteEntryValidator.class})
public class ExecuteEntryValidatorTests extends AbstractRepositorySpec {

    @MockitoSpyBean
    protected ExecuteEntryValidator executeEntryValidator;

    @Test
    public void shouldNotAcceptEntryExecutionWithoutEntry() {
        assertThrows(BusinessRuleException.class, () -> {
            BudgetCategory budgetCategory = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE);

            EntryExecutionJson payload = createObject(EntryExecutionJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
            payload.setBudgetCategoryId(budgetCategory.getId());
            executeEntryValidator.validate(payload);
        });
    }

    @Test
    public void shouldNotAcceptEntryExecutionWithNonExistentEntry() {
        assertThrows(BusinessRuleException.class, () -> {
            BudgetCategory budgetCategory = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE);

            EntryExecutionJson payload = createObject(EntryExecutionJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
            payload.setEntryId(999);
            payload.setBudgetCategoryId(budgetCategory.getId());
            executeEntryValidator.validate(payload);
        });
    }

    @Test
    public void shouldNotAcceptEntryExecutionWithoutBudgetCategory() {
        assertThrows(BusinessRuleException.class, () -> {
            Entry entry = createPersistedObject(Entry.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);

            EntryExecutionJson payload = createObject(EntryExecutionJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
            payload.setEntryId(entry.getId());
            executeEntryValidator.validate(payload);
        });
    }

    @Test
    public void shouldNotAcceptEntryExecutionWithNonExistentBudgetCategory() {
        assertThrows(BusinessRuleException.class, () -> {
            Entry entry = createPersistedObject(Entry.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);

            EntryExecutionJson payload = createObject(EntryExecutionJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
            payload.setEntryId(entry.getId());
            payload.setBudgetCategoryId(999);
            executeEntryValidator.validate(payload);
        });
    }

    @Test
    public void shouldNotAcceptEntryExecutionWithExecutedEntry() {
        assertThrows(BusinessRuleException.class, () -> {
            Entry entry = createPersistedObject(Entry.class, EntryTemplateLoader.VALID_EXECUTED_ENTRY_TEMPLATE);
            BudgetCategory budgetCategory = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE);

            EntryExecutionJson payload = createObject(EntryExecutionJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
            payload.setEntryId(entry.getId());
            payload.setBudgetCategoryId(budgetCategory.getId());
            executeEntryValidator.validate(payload);
        });
    }

}
