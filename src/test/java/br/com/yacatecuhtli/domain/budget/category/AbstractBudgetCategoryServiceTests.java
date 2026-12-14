package br.com.yacatecuhtli.domain.budget.category;

import org.springframework.context.annotation.Import;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@Import({BudgetCategoryValidator.class, BudgetCategoryConverter.class, BudgetCategoryService.class})
public abstract class AbstractBudgetCategoryServiceTests extends AbstractRepositorySpec {

    @MockitoSpyBean
    protected BudgetCategoryValidator budgetCategoryValidator;

    @MockitoSpyBean
    protected BudgetCategoryConverter budgetCategoryConverter;

    @MockitoSpyBean
    protected BudgetCategoryService budgetCategoryService;

}
