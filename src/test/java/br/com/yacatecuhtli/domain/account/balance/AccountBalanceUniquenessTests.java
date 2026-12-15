package br.com.yacatecuhtli.domain.account.balance;

import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import br.com.yacatecuhtli.domain.account.Account;
import br.com.yacatecuhtli.template.AccountTemplateLoader;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
public class AccountBalanceUniquenessTests extends AbstractRepositorySpec {

    @Autowired
    private AccountBalanceRepository repository;

    @Test
    public void shouldKeepOneBalancePerAccountAndMonth() {
        Account account = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
        repository.saveAndFlush(balanceOf(account));

        assertThrows(DataIntegrityViolationException.class, () -> repository.saveAndFlush(balanceOf(account)));
    }

    private AccountBalance balanceOf(Account account) {
        AccountBalance balance = new AccountBalance();
        balance.setAccount(account);
        balance.setYear(2026);
        balance.setMonth(12);
        return balance;
    }

}
