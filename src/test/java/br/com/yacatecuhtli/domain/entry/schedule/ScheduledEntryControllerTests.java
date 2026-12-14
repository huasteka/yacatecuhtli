package br.com.yacatecuhtli.domain.entry.schedule;

import br.com.yacatecuhtli.core.port.ConverterPort;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import br.com.yacatecuhtli.core.AbstractControllerSpec;
import br.com.yacatecuhtli.core.json.JsonResponseFactory;
import br.com.yacatecuhtli.domain.entry.EntryType;
import br.com.yacatecuhtli.template.ScheduledEntryTemplateLoader;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@WebMvcTest(value = ScheduledEntryController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = ConverterPort.class))
@AutoConfigureMockMvc(addFilters = false)
public class ScheduledEntryControllerTests extends AbstractControllerSpec {

    @MockitoBean
    private ScheduledEntryService scheduledEntryService;

    @Test
    public void shouldSendPostRequestToScheduleDeposit() throws Exception {
        doSendPostRequestToSchedule("/api/schedules/deposit", EntryType.DEPOSIT);
    }

    @Test
    public void shouldSendPostRequestToScheduleWithdraw() throws Exception {
        doSendPostRequestToSchedule("/api/schedules/withdraw", EntryType.WITHDRAW);
    }

    private void doSendPostRequestToSchedule(String resource, EntryType type) throws Exception {
        ScheduledEntryJson payload = createObject(ScheduledEntryJson.class, ScheduledEntryTemplateLoader.VALID_SCHEDULED_ENTRY_TEMPLATE);
        BDDMockito.given(this.scheduledEntryService.scheduleEntry(payload, type)).willReturn(payload);
        String json = getJsonMapper().writeValueAsString(payload);
        String result = getJsonMapper().writeValueAsString(JsonResponseFactory.create(payload));
        this.getMvc().perform(MockMvcRequestBuilders.post(resource).contentType(getContentType()).content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.content().json(result));
    }

}
