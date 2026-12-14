package br.com.yacatecuhtli.domain.account;

import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.template.AccountTemplateLoader;
import net.datafaker.Faker;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@DataJpaTest
public class AccountServiceTests extends AbstractAccountServiceTests {

    @Test
    public void shouldListAccounts() {
        int accountQuantity = 10;
        List<Account> accountList = createPersistedObjectList(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE, accountQuantity);
        List<AccountJson> resultSet = accountService.findAll(PageRequest.of(0, 10)).getResult();
        MatcherAssert.assertThat(resultSet.size(), Matchers.equalTo(accountQuantity));
        for (Account account : accountList) {
            resultSet.stream()
                    .filter(result -> account.getId().compareTo(result.getId()) == 0)
                    .forEach(result -> MatcherAssert.assertThat(result, Matchers.samePropertyValuesAs(account.toJson())));
        }
    }

    @Test
    public void shouldFindAccountById() {
        Account savedAccount = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
        int savedAccountId = savedAccount.getId();
        AccountJson result = accountService.findOne(savedAccountId);
        MatcherAssert.assertThat(result.getId(), Matchers.equalTo(savedAccountId));
        MatcherAssert.assertThat(result, Matchers.samePropertyValuesAs(savedAccount.toJson()));
    }

    @Test
    public void shouldSaveAccount() {
        AccountJson payload = createObject(AccountJson.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
        MatcherAssert.assertThat(payload.getId(), Matchers.nullValue());
        AccountJson savedAccount = accountService.save(payload);
        MatcherAssert.assertThat(savedAccount, Matchers.notNullValue());
        MatcherAssert.assertThat(savedAccount.getId(), Matchers.notNullValue());
    }

    @Test
    public void shouldUpdateAccount() {
        AccountJson payload = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE).toJson();
        String oldName = payload.getName();
        payload.setName(new Faker().lorem().characters(15));
        accountService.update(payload.getId(), payload);
        Account updatedAccount = getObject(Account.class, payload.getId());
        MatcherAssert.assertThat(oldName, Matchers.not(Matchers.equalToIgnoringCase(updatedAccount.getName())));
    }

    @Test
    public void shouldDeleteAccount() {
        Integer accountId = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE).getId();
        accountService.destroy(accountId);
        Account deleted = getObject(Account.class, accountId);
        MatcherAssert.assertThat(deleted, Matchers.nullValue());
    }

}
