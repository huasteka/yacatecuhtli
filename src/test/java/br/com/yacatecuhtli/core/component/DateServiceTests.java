package br.com.yacatecuhtli.core.component;

import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.extension.ExtendWith;
import br.com.yacatecuhtli.core.AbstractCoreSpec;
import br.com.yacatecuhtli.core.service.DateService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Calendar;
import java.util.Date;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
public class DateServiceTests extends AbstractCoreSpec {

    @Spy
    private DateService dateService;

    @Test
    public void shouldCreateDate() {
        Date now = new Date(System.currentTimeMillis());
        MatcherAssert.assertThat(truncateMilliseconds(dateService.getNow()), Matchers.equalTo(truncateMilliseconds(now)));
    }

    @Test
    public void shouldAddSecondsToDate() {
        Date now = new Date(System.currentTimeMillis());
        Date oneHourAhead = applyToDate(now, (calendar) -> calendar.add(Calendar.SECOND, 3600));
        MatcherAssert.assertThat(dateService.addSecondsToDate(now, 3600), Matchers.equalTo(oneHourAhead));
    }

    private Date applyToDate(Date object, Consumer<Calendar> apply) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(object);
        apply.accept(calendar);
        return calendar.getTime();
    }

    private Date truncateMilliseconds(Date object) {
        return applyToDate(object, (calendar) -> calendar.set(Calendar.MILLISECOND, 0));
    }

}
