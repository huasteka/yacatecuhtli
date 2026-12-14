package br.com.yacatecuhtli.domain.payment;

import org.springframework.context.annotation.Import;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import br.com.yacatecuhtli.domain.payment.terms.PaymentTermsConverter;
import br.com.yacatecuhtli.domain.payment.terms.PaymentTermsValidator;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@Import({PaymentTypeValidator.class, PaymentTermsValidator.class, PaymentTermsConverter.class, PaymentTypeConverter.class, PaymentTypeService.class})
public abstract class AbstractPaymentTypeServiceTests extends AbstractRepositorySpec {

    @MockitoSpyBean
    protected PaymentTypeValidator paymentTypeValidator;

    @MockitoSpyBean
    protected PaymentTermsValidator paymentTermsValidator;

    @MockitoSpyBean
    protected PaymentTermsConverter paymentTermsConverter;

    @MockitoSpyBean
    protected PaymentTypeConverter paymentTypeConverter;

    @MockitoSpyBean
    protected PaymentTypeService paymentTypeService;

}
