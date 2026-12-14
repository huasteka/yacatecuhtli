package br.com.yacatecuhtli.domain.budget.group;

import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import br.com.yacatecuhtli.template.BudgetGroupTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class BudgetGroupRepositoryTests extends AbstractRepositorySpec {

    @Autowired
    private BudgetGroupRepository budgetGroupRepository;

    @Test
    public void shouldFindByName() {
        BudgetGroup budgetGroup = createPersistedObject(BudgetGroup.class, BudgetGroupTemplateLoader.VALID_BUDGET_GROUP_TEMPLATE);
        BudgetGroup savedBudgetGroup = this.budgetGroupRepository.findByNameLikeIgnoreCase(budgetGroup.getName().toUpperCase());
        MatcherAssert.assertThat(savedBudgetGroup.getId(), Matchers.equalTo(budgetGroup.getId()));
    }

}
