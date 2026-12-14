package br.com.yacatecuhtli.domain.account;

import static org.junit.jupiter.api.Assertions.assertThrows;
import br.com.yacatecuhtli.core.exception.BusinessRuleException;
import br.com.yacatecuhtli.template.AccountTemplateLoader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class AccountServiceValidationTests extends AbstractAccountServiceTests {

    @Test
    public void shouldNotSaveBlankCode() {
        assertThrows(BusinessRuleException.class, () -> {
            AccountJson account = createObject(AccountJson.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
            account.setCode(null);
            accountService.save(account);
        });
    }

    @Test
    public void shouldNotSaveBlankName() {
        assertThrows(BusinessRuleException.class, () -> {
            AccountJson account = createObject(AccountJson.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
            account.setName(null);
            accountService.save(account);
        });
    }

    @Test
    public void shouldNotSaveDuplicatedCode() {
        assertThrows(BusinessRuleException.class, () -> {
            Account original = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
            AccountJson payload = AccountJson.builder().code(original.getCode()).build();
            accountService.save(payload);
        });
    }

    @Test
    public void shouldNotSaveDuplicatedName() {
        assertThrows(BusinessRuleException.class, () -> {
            Account original = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
            AccountJson payload = AccountJson.builder().name(original.getName()).build();
            accountService.save(payload);
        });
    }

    @Test
    public void shouldNotUpdateDuplicatedCode() {
        assertThrows(BusinessRuleException.class, () -> {
            Account original = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
            Account duplicated = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
            AccountJson payload = duplicated.toJson();
            payload.setCode(original.getCode());
            accountService.update(duplicated.getId(), payload);
        });
    }

    @Test
    public void shouldNotUpdateDuplicatedName() {
        assertThrows(BusinessRuleException.class, () -> {
            Account original = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
            Account duplicated = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
            AccountJson payload = duplicated.toJson();
            payload.setName(original.getName());
            accountService.update(duplicated.getId(), payload);
        });
    }

    @Test
    public void shouldNotDeleteIfAccountThatNotExists() {
        assertThrows(BusinessRuleException.class, () -> {
            accountService.destroy(999);
        });
    }

}
