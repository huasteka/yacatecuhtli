package br.com.yacatecuhtli.domain.entry;

import static org.junit.jupiter.api.Assertions.assertThrows;
import br.com.yacatecuhtli.core.exception.BusinessRuleException;
import br.com.yacatecuhtli.domain.account.Account;
import br.com.yacatecuhtli.domain.account.AccountJson;
import br.com.yacatecuhtli.domain.payment.PaymentType;
import br.com.yacatecuhtli.domain.payment.PaymentTypeJson;
import br.com.yacatecuhtli.template.AccountTemplateLoader;
import br.com.yacatecuhtli.template.EntryTemplateLoader;
import br.com.yacatecuhtli.template.PaymentTypeTemplateLoader;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class EntryServiceValidationTests extends AbstractEntryServiceTests {

    @Test
    public void shouldNotSaveIfGrossValueIsBlank() {
        assertThrows(BusinessRuleException.class, () -> {
            EntryJson payload = createValidEntry();
            payload.setGrossValue(null);
            entryService.deposit(payload);
        });
    }

    @Test
    public void shouldNotSaveIfGrossValueIsLesserThanZero() {
        assertThrows(BusinessRuleException.class, () -> {
            EntryJson payload = createValidEntry();
            payload.setGrossValue(payload.getGrossValue().negate());
            entryService.deposit(payload);
        });
    }

    @Test
    public void shouldNotSaveIfPaymentTypeIsBlank() {
        assertThrows(BusinessRuleException.class, () -> {
            EntryJson payload = createValidEntry();
            payload.setPaymentType(null);
            entryService.deposit(payload);
        });
    }

    @Test
    public void shouldNotSaveIfPaymentTypeIsUnavailable() {
        assertThrows(BusinessRuleException.class, () -> {
            PaymentTypeJson unavailable = createObject(PaymentTypeJson.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
            EntryJson payload = createValidEntry();
            unavailable.setId(payload.getPaymentType().getId() + 10);
            payload.setPaymentType(unavailable);
            entryService.deposit(payload);
        });
    }

    @Test
    public void shouldNotSaveIfAccountIsBlank() {
        assertThrows(BusinessRuleException.class, () -> {
            EntryJson payload = createValidEntry();
            payload.setAccount(null);
            entryService.deposit(payload);
        });
    }

    @Test
    public void shouldNotSaveIfAccountIsUnavailable() {
        assertThrows(BusinessRuleException.class, () -> {
            AccountJson unavailable = createObject(AccountJson.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
            EntryJson payload = createValidEntry();
            unavailable.setId(payload.getAccount().getId() + 10);
            payload.setAccount(unavailable);
            entryService.deposit(payload);
        });
    }

    @Test
    public void shouldIgnoreTheValuesOnlyTheServerDecides() {
        EntryJson payload = createValidEntry();
        payload.setNetValue(new BigDecimal("999999"));
        payload.setExecutedAt(new Date());

        EntryJson saved = entryService.deposit(payload);

        assertNotEquals(0, payload.getNetValue().compareTo(saved.getNetValue()));
        assertTrue(saved.getNetValue().compareTo(saved.getGrossValue().add(saved.getAddition())) <= 0);
        assertNull(saved.getExecutedAt());
    }

    @Test
    public void shouldNotSaveIfNetValueWouldBeNegative() {
        EntryJson payload = createValidEntry();
        payload.setDiscount(payload.getGrossValue().add(payload.getAddition()).add(BigDecimal.ONE));

        assertThrows(BusinessRuleException.class, () -> entryService.deposit(payload));
    }

    @Test
    public void shouldNotSaveNegativeAdditionOrDiscount() {
        EntryJson payload = createValidEntry();
        payload.setDiscount(BigDecimal.ONE.negate());

        assertThrows(BusinessRuleException.class, () -> entryService.deposit(payload));
    }

    private EntryJson createValidEntry() {
        AccountJson operationAccount = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE).toJson();
        PaymentTypeJson operationPaymentType = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE).toJson();

        EntryJson payload = createObject(EntryJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
        payload.setAccount(operationAccount);
        payload.setPaymentType(operationPaymentType);
        return payload;
    }

}
