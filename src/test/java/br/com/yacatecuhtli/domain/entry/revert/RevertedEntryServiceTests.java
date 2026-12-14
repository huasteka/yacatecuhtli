package br.com.yacatecuhtli.domain.entry.revert;

import org.springframework.context.annotation.Import;
import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.domain.account.balance.AbstractAccountBalanceServiceTests;
import br.com.yacatecuhtli.domain.entry.Entry;
import br.com.yacatecuhtli.domain.entry.EntryConverter;
import br.com.yacatecuhtli.domain.entry.EntryType;
import br.com.yacatecuhtli.template.EntryTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@DataJpaTest
@Import({ReversedEntryValidator.class, EntryConverter.class, EntryReversalConverter.class, ReversedEntryService.class})
public class RevertedEntryServiceTests extends AbstractAccountBalanceServiceTests {

    @MockitoSpyBean
    protected ReversedEntryValidator reversedEntryValidator;

    @MockitoSpyBean
    protected EntryConverter entryConverter;

    @MockitoSpyBean
    protected EntryReversalConverter entryReversalConverter;

    @MockitoSpyBean
    protected ReversedEntryService reversedEntryService;

    @Autowired
    protected ReversedEntryRepository reversedEntryRepository;

    @Test
    public void shouldReverseEntry() {
        Entry reverseEntry = createPersistedObject(Entry.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
        EntryReversalJson payload = new EntryReversalJson(reverseEntry.getId());
        reversedEntryService.reverse(payload);
        ReversedEntry reversedEntry = reversedEntryRepository.findByReverseId(reverseEntry.getId());

        MatcherAssert.assertThat(reversedEntry, Matchers.notNullValue());
        MatcherAssert.assertThat(reversedEntry.getReverse(), Matchers.notNullValue());
        MatcherAssert.assertThat(reversedEntry.getReverse().getReversedAt(), Matchers.notNullValue());
        MatcherAssert.assertThat(reversedEntry.getReversed(), Matchers.notNullValue());
        MatcherAssert.assertThat(reversedEntry.getReversed().getReversedAt(), Matchers.notNullValue());

        MatcherAssert.assertThat(reversedEntry.getReversed().getType(), Matchers.equalTo(EntryType.getReverseType(reverseEntry.getType())));
        MatcherAssert.assertThat(reversedEntry.getReversed().getAccount(), Matchers.equalTo(reverseEntry.getAccount()));
        MatcherAssert.assertThat(reversedEntry.getReversed().getPaymentType(), Matchers.equalTo(reverseEntry.getPaymentType()));

        MatcherAssert.assertThat(reversedEntry.getReversed().getGrossValue(), Matchers.equalTo(reverseEntry.getGrossValue()));
        MatcherAssert.assertThat(reversedEntry.getReversed().getNetValue(), Matchers.equalTo(reverseEntry.getNetValue()));
        MatcherAssert.assertThat(reversedEntry.getReversed().getAddition(), Matchers.equalTo(reverseEntry.getAddition()));
        MatcherAssert.assertThat(reversedEntry.getReversed().getDiscount(), Matchers.equalTo(reverseEntry.getDiscount()));
    }

}
