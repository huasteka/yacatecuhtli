package br.com.yacatecuhtli.domain.entry;

import java.time.temporal.ChronoUnit;
import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import br.com.yacatecuhtli.domain.account.Account;
import br.com.yacatecuhtli.template.EntryTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Date;
import java.util.List;

@DataJpaTest
public class EntryRepositoryTests extends AbstractRepositorySpec {

    @Autowired
    private EntryRepository entryRepository;

    @Test
    public void shouldPaginateFindByAccount() {
        List<Entry> entryList = createPersistedObjectList(Entry.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE, 12);
        Date issuedDate = entryList.get(0).getIssuedAt();
        Account mainAccount = entryList.get(0).getAccount();
        entryList.stream().forEach(entry -> nomalizeCommonValues(entry, mainAccount, issuedDate));
        Page<Entry> resultSet = entryRepository.findAllByAccountIdOrderByIssuedAtDesc(mainAccount.getId(), PageRequest.of(1, 10));
        MatcherAssert.assertThat(resultSet, Matchers.notNullValue());
        MatcherAssert.assertThat(resultSet.getNumber(), Matchers.equalTo(1));
        MatcherAssert.assertThat(resultSet.getTotalPages(), Matchers.equalTo(2));
        MatcherAssert.assertThat(resultSet.getTotalElements(), Matchers.equalTo(12L));
        MatcherAssert.assertThat(resultSet.getContent(), Matchers.equalTo(entryList.subList(10, 12)));
    }

    private void nomalizeCommonValues(Entry entry, Account account, Date issuedDate) {
        entry.setAccount(account);
        entry.setIssuedAt(Date.from(issuedDate.toInstant().plus(1, ChronoUnit.DAYS)));
        persist(entry);
    }

}
