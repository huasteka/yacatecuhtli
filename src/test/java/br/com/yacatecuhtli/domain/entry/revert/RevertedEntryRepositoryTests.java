package br.com.yacatecuhtli.domain.entry.revert;

import org.hamcrest.MatcherAssert;
import br.com.yacatecuhtli.core.AbstractRepositorySpec;
import br.com.yacatecuhtli.template.ReversedEntryTemplateLoader;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class RevertedEntryRepositoryTests extends AbstractRepositorySpec {

    @Autowired
    private ReversedEntryRepository reversedEntryRepository;

    @Test
    public void shouldFindReversedEntryByReverseEntryId() {
        ReversedEntry reversedEntry = createPersistedObject(ReversedEntry.class, ReversedEntryTemplateLoader.VALID_REVERSED_ENTRY_TEMPLATE);
        MatcherAssert.assertThat(reversedEntry.getReverse(), Matchers.notNullValue());
        MatcherAssert.assertThat(reversedEntry.getReverse().getId(), Matchers.notNullValue());

        ReversedEntry result = reversedEntryRepository.findByReverseId(reversedEntry.getReverse().getId());
        MatcherAssert.assertThat(result, Matchers.equalTo(reversedEntry));
    }

}
