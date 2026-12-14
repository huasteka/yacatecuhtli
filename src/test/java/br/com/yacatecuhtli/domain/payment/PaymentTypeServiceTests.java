package br.com.yacatecuhtli.domain.payment;

import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.domain.account.Account;
import br.com.yacatecuhtli.domain.account.AccountJson;
import br.com.yacatecuhtli.template.AccountTemplateLoader;
import br.com.yacatecuhtli.template.PaymentTypeTemplateLoader;
import net.datafaker.Faker;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@DataJpaTest
public class PaymentTypeServiceTests extends AbstractPaymentTypeServiceTests {

    @Test
    public void shouldListPaymentTypes() {
        int paymentTypeQuantity = 10;
        List<PaymentType> paymentTypeList = createPersistedObjectList(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE, paymentTypeQuantity);
        List<PaymentTypeJson> resultSet = paymentTypeService.findAll(PageRequest.of(0, 10)).getResult();
        MatcherAssert.assertThat(resultSet.size(), Matchers.equalTo(paymentTypeQuantity));
        for (PaymentType paymentType : paymentTypeList) {
            resultSet.stream()
                    .filter(result -> paymentType.getId().compareTo(result.getId()) == 0)
                    .forEach(result -> MatcherAssert.assertThat(result, Matchers.samePropertyValuesAs(paymentType.toJson())));
        }
    }

    @Test
    public void shouldFindPaymentTypeById() {
        PaymentType savedPaymentType = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
        int savedPaymentTypeId = savedPaymentType.getId();
        PaymentTypeJson result = paymentTypeService.findOne(savedPaymentTypeId);
        MatcherAssert.assertThat(result.getId(), Matchers.equalTo(savedPaymentTypeId));
        MatcherAssert.assertThat(result, Matchers.samePropertyValuesAs(savedPaymentType.toJson()));
    }

    @Test
    public void shouldSavePaymentType() {
        AccountJson validAccount = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE).toJson();
        PaymentTypeJson payload = createObject(PaymentTypeJson.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
        payload.setPaymentAccount(validAccount);
        MatcherAssert.assertThat(payload.getId(), Matchers.nullValue());
        PaymentTypeJson savedPaymentType = paymentTypeService.save(payload);
        MatcherAssert.assertThat(savedPaymentType, Matchers.notNullValue());
        MatcherAssert.assertThat(savedPaymentType.getId(), Matchers.notNullValue());
    }

    @Test
    public void shouldUpdatePaymentType() {
        PaymentTypeJson payload = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE).toJson();
        String oldName = payload.getName();
        payload.setName(new Faker().lorem().characters(15));
        paymentTypeService.update(payload.getId(), payload);
        PaymentType updatedPaymentType = getObject(PaymentType.class, payload.getId());
        MatcherAssert.assertThat(oldName, Matchers.not(Matchers.equalToIgnoringCase(updatedPaymentType.getName())));
    }

    @Test
    public void shouldDeletePaymentType() {
        Integer paymentTypeId = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE).getId();
        paymentTypeService.destroy(paymentTypeId);
        PaymentType deleted = getObject(PaymentType.class, paymentTypeId);
        MatcherAssert.assertThat(deleted, Matchers.nullValue());
    }

}
