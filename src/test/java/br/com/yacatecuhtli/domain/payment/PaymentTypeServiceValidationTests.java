package br.com.yacatecuhtli.domain.payment;

import static org.junit.jupiter.api.Assertions.assertThrows;
import br.com.yacatecuhtli.core.exception.BusinessRuleException;
import br.com.yacatecuhtli.template.PaymentTypeTemplateLoader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class PaymentTypeServiceValidationTests extends AbstractPaymentTypeServiceTests {

    @Test
    public void shouldNotSaveBlankName() {
        assertThrows(BusinessRuleException.class, () -> {
            PaymentTypeJson invalid = createObject(PaymentTypeJson.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
            invalid.setName(null);
            paymentTypeService.save(invalid);
        });
    }

    @Test
    public void shouldNotSaveDuplicatedName() {
        assertThrows(BusinessRuleException.class, () -> {
            PaymentType original = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
            PaymentTypeJson payload = PaymentTypeJson.builder()
                    .name(original.getName())
                    .terms(original.getTerms().toJson())
                    .paymentAccount(original.getPaymentAccount().toJson())
                    .build();
            paymentTypeService.save(payload);
        });
    }

    @Test
    public void shouldNotUpdateDuplicatedPaymentType() {
        assertThrows(BusinessRuleException.class, () -> {
            PaymentType original = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
            PaymentType duplicated = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
            PaymentTypeJson payload = duplicated.toJson();
            payload.setName(original.getName());
            paymentTypeService.update(duplicated.getId(), payload);
        });
    }

    @Test
    public void shouldNotDeleteIfPaymentTypeNotExists() {
        assertThrows(BusinessRuleException.class, () -> {
            paymentTypeService.destroy(999);
        });
    }

}
