package br.com.yacatecuhtli.domain.entry;

import java.time.temporal.ChronoUnit;
import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.core.json.JsonPagedResponse;
import br.com.yacatecuhtli.domain.account.Account;
import br.com.yacatecuhtli.domain.account.AccountJson;
import br.com.yacatecuhtli.domain.payment.PaymentType;
import br.com.yacatecuhtli.domain.payment.PaymentTypeJson;
import br.com.yacatecuhtli.template.AccountTemplateLoader;
import br.com.yacatecuhtli.template.EntryTemplateLoader;
import br.com.yacatecuhtli.template.PaymentTypeTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.util.Date;
import java.util.List;
import java.util.function.Function;

@DataJpaTest
public class EntryServiceTests extends AbstractEntryServiceTests {

    @Test
    public void shouldMakeDepositToAccount() {
        doPerformOperation(EntryType.DEPOSIT, entryService::deposit);
    }

    @Test
    public void shouldMakeWithdrawFromAccount() {
        doPerformOperation(EntryType.WITHDRAW, entryService::withdraw);
    }

    private void doPerformOperation(EntryType type, Function<EntryJson, EntryJson> functionTest) {
        AccountJson operationAccount = createPersistedObject(Account.class, AccountTemplateLoader.VALID_ACCOUNT_TEMPLATE).toJson();
        PaymentTypeJson operationPaymentType = createPersistedObject(PaymentType.class, PaymentTypeTemplateLoader.VALID_PAYMENT_TYPE_TEMPLATE).toJson();

        EntryJson payload = createObject(EntryJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
        payload.setType(type);
        payload.setAccount(operationAccount);
        payload.setPaymentType(operationPaymentType);

        MatcherAssert.assertThat(payload.getId(), Matchers.nullValue());
        EntryJson savedEntry = functionTest.apply(payload);
        MatcherAssert.assertThat(savedEntry, Matchers.notNullValue());
        MatcherAssert.assertThat(savedEntry.getId(), Matchers.notNullValue());
        MatcherAssert.assertThat(savedEntry.getAccount().getId(), Matchers.equalTo(operationAccount.getId()));
        MatcherAssert.assertThat(savedEntry.getPaymentType().getId(), Matchers.equalTo(operationPaymentType.getId()));
    }

    @Test
    public void shouldFindPaginatedEntriesByAccount() {
        List<Entry> entryList = createPersistedObjectList(Entry.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE, 12);
        Account mainAccount = entryList.get(0).getAccount();
        Date issuedDate = entryList.get(0).getIssuedAt();
        entryList.forEach((entry) -> normalizeCommonValues(entry, mainAccount, issuedDate));

        JsonPagedResponse<EntryJson> result = this.entryService.findByAccount(mainAccount.getId(), PageRequest.of(1, 10));
        MatcherAssert.assertThat(result, Matchers.notNullValue());
        MatcherAssert.assertThat(result.getMeta(), Matchers.notNullValue());
        MatcherAssert.assertThat(result.getMeta().getCurrentPage(), Matchers.equalTo(1));
        MatcherAssert.assertThat(result.getMeta().getPageSize(), Matchers.equalTo(10));
        MatcherAssert.assertThat(result.getMeta().getTotalPages(), Matchers.equalTo(2));
        MatcherAssert.assertThat(result.getMeta().getTotalItems(), Matchers.equalTo(12L));
        MatcherAssert.assertThat(result.getResult(), Matchers.notNullValue());
        MatcherAssert.assertThat(result.getResult().size(), Matchers.equalTo(2));
        MatcherAssert.assertThat(result.getResult().get(0), Matchers.equalTo(entryList.get(10).toJson()));
        MatcherAssert.assertThat(result.getResult().get(1), Matchers.equalTo(entryList.get(11).toJson()));
    }

    @Test
    public void shouldFindEntriesByCode() {
        String fixedCode = "THIS1IS2FORTUNE3CODE4";
        List<Entry> entryList = createPersistedObjectList(Entry.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE, 5);
        entryList.forEach(e -> e.setCode(fixedCode));
        persist(entryList);

        List<EntryJson> result = this.entryService.findByCode(fixedCode);
        MatcherAssert.assertThat(result, Matchers.notNullValue());
        MatcherAssert.assertThat(result.size(), Matchers.equalTo(5));
        result.forEach(r -> MatcherAssert.assertThat(r.getCode(), Matchers.equalTo(fixedCode)));
    }

    private void normalizeCommonValues(Entry entry, Account account, Date issuedDate) {
        entry.setAccount(account);
        entry.setIssuedAt(Date.from(issuedDate.toInstant().plus(1, ChronoUnit.DAYS)));
        persist(entry);
    }

}
