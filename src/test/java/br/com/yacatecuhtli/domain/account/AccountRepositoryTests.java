package br.com.yacatecuhtli.domain.account;

import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import br.com.yacatecuhtli.template.AccountTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class AccountRepositoryTests extends AbstractRepositorySpec {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    public void shouldFindByCode() {
        Account account = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
        Account savedAccount = this.accountRepository.findByCodeLikeIgnoreCase(account.getCode().toUpperCase());
        MatcherAssert.assertThat(savedAccount.getId(), Matchers.equalTo(account.getId()));
    }

    @Test
    public void shouldFindByName() {
        Account account = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
        Account savedAccount = this.accountRepository.findByNameLikeIgnoreCase(account.getName().toUpperCase());
        MatcherAssert.assertThat(savedAccount.getId(), Matchers.equalTo(account.getId()));
    }

}
