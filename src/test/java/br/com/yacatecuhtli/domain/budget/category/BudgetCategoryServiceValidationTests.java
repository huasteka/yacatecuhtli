package br.com.yacatecuhtli.domain.budget.category;

import static org.junit.jupiter.api.Assertions.assertThrows;
import br.com.yacatecuhtli.core.exception.BusinessRuleException;
import br.com.yacatecuhtli.domain.budget.group.BudgetGroup;
import br.com.yacatecuhtli.domain.budget.group.BudgetGroupJson;
import br.com.yacatecuhtli.template.BudgetCategoryTemplateLoader;
import br.com.yacatecuhtli.template.BudgetGroupTemplateLoader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class BudgetCategoryServiceValidationTests extends AbstractBudgetCategoryServiceTests {

    @Test
    public void shouldNotSaveBlankName() {
        assertThrows(BusinessRuleException.class, () -> {
            BudgetGroup validBudgetGroup = createPersistedObject(BudgetGroup.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE);
            BudgetCategoryJson payload = createObject(BudgetCategoryJson.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE);
            payload.setGroup(validBudgetGroup.toJson());
            payload.setName(null);
            budgetCategoryService.save(payload);
        });
    }

    @Test
    public void shouldNotSaveDuplicatedName() {
        assertThrows(BusinessRuleException.class, () -> {
            BudgetCategory original = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE);
            BudgetCategoryJson payload = BudgetCategoryJson.builder().name(original.getName()).build();
            budgetCategoryService.save(payload);
        });
    }

    @Test
    public void shouldNotUpdateBudgetCategoryWithoutGroup() {
        assertThrows(BusinessRuleException.class, () -> {
            BudgetCategoryJson payload = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE).toJson();
            payload.setGroup(null);
            budgetCategoryService.update(payload.getId(), payload);
        });
    }

    @Test
    public void shouldNotUpdateBudgetCategoryWithInvalidGroup() {
        assertThrows(BusinessRuleException.class, () -> {
            BudgetCategoryJson payload = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE).toJson();
            int budgetGroupId = payload.getGroup().getId();
            payload.setGroup(BudgetGroupJson.builder().id(budgetGroupId + 1).build());
            budgetCategoryService.update(payload.getId(), payload);
        });
    }

    @Test
    public void shouldNotUpdateDuplicatedBudgetCategory() {
        assertThrows(BusinessRuleException.class, () -> {
            BudgetCategory original = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE);
            BudgetCategory duplicated = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE);
            BudgetCategoryJson payload = duplicated.toJson();
            payload.setName(original.getName());
            budgetCategoryService.update(duplicated.getId(), payload);
        });
    }

    @Test
    public void shouldNotDeleteIfBudgetCategoryNotExists() {
        assertThrows(BusinessRuleException.class, () -> {
            budgetCategoryService.destroy(999);
        });
    }

}
