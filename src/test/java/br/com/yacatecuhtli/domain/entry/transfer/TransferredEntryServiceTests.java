package br.com.yacatecuhtli.domain.entry.transfer;

import org.springframework.context.annotation.Import;
import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.domain.account.Account;
import br.com.yacatecuhtli.domain.account.balance.AbstractAccountBalanceServiceTests;
import br.com.yacatecuhtli.domain.entry.EntryType;
import br.com.yacatecuhtli.domain.payment.PaymentType;
import br.com.yacatecuhtli.template.AccountTemplateLoader;
import br.com.yacatecuhtli.template.PaymentTypeTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;

@DataJpaTest
@Import({TransferredEntryValidator.class, AccountTransferConverter.class, TransferredEntryService.class})
public class TransferredEntryServiceTests extends AbstractAccountBalanceServiceTests {

    @MockitoSpyBean
    protected TransferredEntryValidator transferredEntryValidator;

    @MockitoSpyBean
    protected AccountTransferConverter accountTransferConverter;

    @MockitoSpyBean
    protected TransferredEntryService transferredEntryService;

    @Test
    public void shouldTransferEntryFromAccount() {
        BigDecimal transferredValue = BigDecimal.TEN.multiply(BigDecimal.TEN);

        PaymentType paymentType = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
        Account sourceAccount = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
        Account targetAccount = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);

        AccountTransferJson payload = new AccountTransferJson();
        payload.setPaymentTypeId(paymentType.getId());
        payload.setSourceAccountId(sourceAccount.getId());
        payload.setTargetAccountId(targetAccount.getId());
        payload.setAmount(transferredValue);

        TransferredEntryJson result = transferredEntryService.transfer(payload);
        MatcherAssert.assertThat(result.getId(), Matchers.notNullValue());

        MatcherAssert.assertThat(result.getSource(), Matchers.notNullValue());
        MatcherAssert.assertThat(result.getSource().getType(), Matchers.equalTo(EntryType.WITHDRAW));
        MatcherAssert.assertThat(result.getSource().getGrossValue(), Matchers.equalTo(transferredValue));
        MatcherAssert.assertThat(result.getSource().getNetValue(), Matchers.equalTo(transferredValue));

        MatcherAssert.assertThat(result.getTarget(), Matchers.notNullValue());
        MatcherAssert.assertThat(result.getTarget().getType(), Matchers.equalTo(EntryType.DEPOSIT));
        MatcherAssert.assertThat(result.getTarget().getGrossValue(), Matchers.equalTo(transferredValue));
        MatcherAssert.assertThat(result.getTarget().getNetValue(), Matchers.equalTo(transferredValue));
    }

}
