package br.com.yacatecuhtli.domain.account;

import org.springframework.context.annotation.Import;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@Import({AccountValidator.class, AccountConverter.class, AccountService.class})
public abstract class AbstractAccountServiceTests extends AbstractRepositorySpec {

    @MockitoSpyBean
    protected AccountValidator accountValidator;

    @MockitoSpyBean
    protected AccountConverter accountConverter;

    @MockitoSpyBean
    protected AccountService accountService;

}
