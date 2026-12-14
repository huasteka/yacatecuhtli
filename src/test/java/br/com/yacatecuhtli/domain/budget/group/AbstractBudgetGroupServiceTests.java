package br.com.yacatecuhtli.domain.budget.group;

import org.springframework.context.annotation.Import;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@Import({BudgetGroupValidator.class, BudgetGroupConverter.class, BudgetGroupService.class})
public abstract class AbstractBudgetGroupServiceTests extends AbstractRepositorySpec {

    @MockitoSpyBean
    protected BudgetGroupValidator budgetGroupValidator;

    @MockitoSpyBean
    protected BudgetGroupConverter budgetGroupConverter;

    @MockitoSpyBean
    protected BudgetGroupService budgetGroupService;

}
