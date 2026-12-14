package br.com.yacatecuhtli.core.component;

import org.hamcrest.MatcherAssert;
import static org.junit.jupiter.api.Assertions.assertThrows;
import br.com.yacatecuhtli.core.AbstractCoreSpec;
import br.com.yacatecuhtli.core.exception.BusinessRuleException;
import br.com.yacatecuhtli.core.message.JsonErrorMessageHolder;
import br.com.yacatecuhtli.core.message.TestMessageCode;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

public class BusinessRuleExceptionTests extends AbstractCoreSpec {

    @Test
    public void shouldThrowExceptionIfListIsNotEmpty() {
        assertThrows(BusinessRuleException.class, () -> {
            BusinessRuleException exception = new BusinessRuleException();
            exception.addMessage(TestMessageCode.TEST_MESSAGE_CODE);
            exception.addMessage(TestMessageCode.TEST_MESSAGE_CODE_2);
            MatcherAssert.assertThat(exception.getErrors().size(), Matchers.equalTo(2));
            exception.throwException();
        });
    }

    @Test
    public void shouldThrowExceptionIfConditionIsTrue() {
        assertThrows(BusinessRuleException.class, () -> {
            BusinessRuleException exception = new BusinessRuleException();
            exception.addMessage(() -> true, TestMessageCode.TEST_MESSAGE_CODE);
            MatcherAssert.assertThat(exception.getErrors().size(), Matchers.equalTo(1));
            exception.throwException();
        });
    }

    @Test
    public void shouldNotThrowExceptionIfConditionIsFalse() {
        BusinessRuleException exception = new BusinessRuleException();
        exception.addMessage(() -> false, TestMessageCode.TEST_MESSAGE_CODE);
        MatcherAssert.assertThat(exception.getErrors(), Matchers.emptyCollectionOf(JsonErrorMessageHolder.class));
        exception.throwException();
    }

    @Test
    public void shouldNotThrowExceptionWhenListIsEmpty() {
        BusinessRuleException exception = new BusinessRuleException();
        MatcherAssert.assertThat(exception.getErrors(), Matchers.emptyCollectionOf(JsonErrorMessageHolder.class));
        exception.throwException();
    }

}
