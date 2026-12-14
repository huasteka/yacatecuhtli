package br.com.yacatecuhtli.domain.payment;

import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import br.com.yacatecuhtli.template.PaymentTypeTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class PaymentTypeRepositoryTests extends AbstractRepositorySpec {

    @Autowired
    private PaymentTypeRepository paymentTypeRepository;

    @Test
    public void shouldFindByName() {
        PaymentType paymentType = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
        PaymentType savedPaymentType = this.paymentTypeRepository.findByNameLikeIgnoreCase(paymentType.getName().toUpperCase());
        MatcherAssert.assertThat(savedPaymentType.getId(), Matchers.equalTo(paymentType.getId()));
    }

}
