package br.com.yacatecuhtli.domain.account.balance;

import org.hamcrest.MatcherAssert;
import java.math.BigDecimal;
import java.util.List;

import org.hamcrest.Matchers;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.yacatecuhtli.core.SystemTime;
import br.com.yacatecuhtli.domain.account.Account;
import br.com.yacatecuhtli.domain.entry.Entry;
import br.com.yacatecuhtli.domain.entry.EntryType;
import br.com.yacatecuhtli.domain.payment.PaymentType;
import br.com.yacatecuhtli.template.AccountTemplateLoader;
import br.com.yacatecuhtli.template.EntryTemplateLoader;
import br.com.yacatecuhtli.template.PaymentTypeTemplateLoader;

@DataJpaTest
public class AccountBalanceServiceTests extends AbstractAccountBalanceServiceTests {

    @Test
    public void shouldAccumulateValuesIntoAccount() {
        Account account = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE);
        PaymentType paymentType = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE);
        List<Entry> entries = createObjectList(Entry.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE, 10);
        BigDecimal balance = BigDecimal.ZERO;
        for (Entry entry : entries) {
            entry.setAccount(account);
            entry.setPaymentType(paymentType);
            balance = balance.add(EntryType.DEPOSIT.equals(entry.getType()) ? entry.getTotal() : entry.getTotal().negate());
        }
        this.persist(entries);
        entries.forEach(accountBalanceService::performOperation);

        LocalDate date = LocalDate.ofInstant(SystemTime.INSTANCE.getNow().toInstant(), ZoneId.systemDefault());
        AccountBalance accountBalance = accountBalanceService.findByAccount(account, date.getYear(), date.getMonthValue());
        MatcherAssert.assertThat(accountBalance.getBalance(), Matchers.equalTo(balance));
    }

}
