package br.com.yacatecuhtli.domain.budget.category;

import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import br.com.yacatecuhtli.template.BudgetCategoryTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class BudgetCategoryRepositoryTests extends AbstractRepositorySpec {

    @Autowired
    private BudgetCategoryRepository budgetCategoryRepository;

    @Test
    public void shouldFindByName() {
        BudgetCategory budgetCategory = createPersistedObject(BudgetCategory.class, BudgetCategoryTemplateLoader.VALID_BUDGET_CATEGORY_TEMPLATE);
        BudgetCategory savedBudgetCategory = this.budgetCategoryRepository.findByNameLikeIgnoreCase(budgetCategory.getName().toUpperCase());
        MatcherAssert.assertThat(savedBudgetCategory.getId(), Matchers.equalTo(budgetCategory.getId()));
    }

}
