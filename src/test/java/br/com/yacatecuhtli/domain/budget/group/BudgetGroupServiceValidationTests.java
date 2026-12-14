package br.com.yacatecuhtli.domain.budget.group;

import static org.junit.jupiter.api.Assertions.assertThrows;
import br.com.yacatecuhtli.core.exception.BusinessRuleException;
import br.com.yacatecuhtli.template.BudgetGroupTemplateLoader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class BudgetGroupServiceValidationTests extends AbstractBudgetGroupServiceTests {

    @Test
    public void shouldNotSaveBlankName() {
        assertThrows(BusinessRuleException.class, () -> {
            BudgetGroupJson invalid = createObject(BudgetGroupJson.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE);
            invalid.setName(null);
            budgetGroupService.save(invalid);
        });
    }

    @Test
    public void shouldNotSaveDuplicatedName() {
        assertThrows(BusinessRuleException.class, () -> {
            BudgetGroup original = createPersistedObject(BudgetGroup.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE);
            BudgetGroupJson payload = BudgetGroupJson.builder().name(original.getName()).build();
            budgetGroupService.save(payload);
        });
    }

    @Test
    public void shouldNotUpdateDuplicatedBudgetGroup() {
        assertThrows(BusinessRuleException.class, () -> {
            BudgetGroup original = createPersistedObject(BudgetGroup.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE);
            BudgetGroup duplicated = createPersistedObject(BudgetGroup.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE);
            BudgetGroupJson payload = duplicated.toJson();
            payload.setName(original.getName());
            budgetGroupService.update(duplicated.getId(), payload);
        });
    }

    @Test
    public void shouldNotDeleteIfBudgetGroupNosExists() {
        assertThrows(BusinessRuleException.class, () -> {
            budgetGroupService.destroy(999);
        });
    }

}
