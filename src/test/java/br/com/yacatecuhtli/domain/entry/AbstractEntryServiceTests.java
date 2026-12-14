package br.com.yacatecuhtli.domain.entry;

import org.springframework.context.annotation.Import;
import br.com.yacatecuhtli.domain.account.balance.AbstractAccountBalanceServiceTests;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@Import({EntryValidator.class, EntryConverter.class, EntryService.class})
public abstract class AbstractEntryServiceTests extends AbstractAccountBalanceServiceTests {

    @MockitoSpyBean
    protected EntryValidator entryValidator;

    @MockitoSpyBean
    protected EntryConverter entryConverter;

    @MockitoSpyBean
    protected EntryService entryService;

}
