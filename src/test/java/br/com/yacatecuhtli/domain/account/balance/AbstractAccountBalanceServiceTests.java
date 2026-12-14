package br.com.yacatecuhtli.domain.account.balance;

import org.springframework.context.annotation.Import;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import br.com.yacatecuhtli.core.service.DateService;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@Import({AccountBalanceService.class, DateService.class})
public abstract class AbstractAccountBalanceServiceTests extends AbstractRepositorySpec {

    @MockitoSpyBean
    protected AccountBalanceService accountBalanceService;

    @MockitoSpyBean
    protected DateService dateService;

}
