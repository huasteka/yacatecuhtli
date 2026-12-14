package br.com.yacatecuhtli.domain.budget.group;

import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.template.BudgetGroupTemplateLoader;
import net.datafaker.Faker;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@DataJpaTest
public class BudgetGroupServiceTests extends AbstractBudgetGroupServiceTests {

    @Test
    public void shouldListBudgetGroups() {
        int budgetGroupQuantity = 10;
        List<BudgetGroup> budgetGroupList = createPersistedObjectList(BudgetGroup.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE, budgetGroupQuantity);
        List<BudgetGroupJson> resultSet = budgetGroupService.findAll(PageRequest.of(0, 10)).getResult();
        MatcherAssert.assertThat(resultSet.size(), Matchers.equalTo(budgetGroupQuantity));
        for (BudgetGroup budgetGroup : budgetGroupList) {
            resultSet.stream()
                    .filter(result -> budgetGroup.getId().compareTo(result.getId()) == 0)
                    .forEach(result -> MatcherAssert.assertThat(result, Matchers.samePropertyValuesAs(budgetGroup.toJson())));
        }
    }

    @Test
    public void shouldFindBudgetGroupById() {
        BudgetGroup savedBudgetGroup = createPersistedObject(BudgetGroup.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE);
        int savedBudgetGroupId = savedBudgetGroup.getId();
        BudgetGroupJson result = budgetGroupService.findOne(savedBudgetGroupId);
        MatcherAssert.assertThat(result.getId(), Matchers.equalTo(savedBudgetGroupId));
        MatcherAssert.assertThat(result, Matchers.samePropertyValuesAs(savedBudgetGroup.toJson()));
    }

    @Test
    public void shouldSaveBudgetGroup() {
        BudgetGroupJson payload = createObject(BudgetGroupJson.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE);
        MatcherAssert.assertThat(payload.getId(), Matchers.nullValue());
        BudgetGroupJson savedBudgetGroup = budgetGroupService.save(payload);
        MatcherAssert.assertThat(savedBudgetGroup, Matchers.notNullValue());
        MatcherAssert.assertThat(savedBudgetGroup.getId(), Matchers.notNullValue());
    }

    @Test
    public void shouldUpdateBudgetGroup() {
        BudgetGroupJson payload = createPersistedObject(BudgetGroup.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE).toJson();
        String oldName = payload.getName();
        payload.setName(new Faker().lorem().characters(15));
        budgetGroupService.update(payload.getId(), payload);
        BudgetGroup updatedBudgetGroup = getObject(BudgetGroup.class, payload.getId());
        MatcherAssert.assertThat(oldName, Matchers.not(Matchers.equalToIgnoringCase(updatedBudgetGroup.getName())));
    }

    public void shouldDeleteBudgetGroup() {
        Integer budgetGroupId = createPersistedObject(BudgetGroup.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE).getId();
        budgetGroupService.destroy(budgetGroupId);
        BudgetGroup deleted = getObject(BudgetGroup.class, budgetGroupId);
        MatcherAssert.assertThat(deleted, Matchers.nullValue());
    }

}
