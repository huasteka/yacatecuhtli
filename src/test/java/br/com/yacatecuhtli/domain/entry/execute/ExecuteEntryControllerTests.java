package br.com.yacatecuhtli.domain.entry.execute;

import br.com.yacatecuhtli.core.port.ConverterPort;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import br.com.yacatecuhtli.core.AbstractControllerSpec;
import br.com.yacatecuhtli.core.json.JsonResponseFactory;
import br.com.yacatecuhtli.domain.entry.EntryJson;
import br.com.yacatecuhtli.template.EntryTemplateLoader;
import br.com.yacatecuhtli.template.ExecuteEntryTemplateLoader;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@WebMvcTest(value = ExecuteEntryController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = ConverterPort.class))
@AutoConfigureMockMvc(addFilters = false)
public class ExecuteEntryControllerTests extends AbstractControllerSpec {

    private static final Integer MOCK_ENTRY_ID = 1;

    @MockitoBean
    private ExecuteEntryService executionService;

    @Test
    public void shouldSendPostRequestToExecuteEntry() throws Exception {
        EntryExecutionJson payload = createObject(EntryExecutionJson.class, ExecuteEntryTemplateLoader.VALID_EXECUTED_ENTRY_TEMPLATE);
        payload.setEntryId(MOCK_ENTRY_ID);
        EntryJson resultJson = createObject(EntryJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
        BDDMockito.given(this.executionService.executeEntry(payload)).willReturn(resultJson);
        String json = getJsonMapper().writeValueAsString(payload);
        String result = getJsonMapper().writeValueAsString(JsonResponseFactory.create(resultJson));
        this.getMvc().perform(MockMvcRequestBuilders.post("/api/entries/1/execute").contentType(getContentType()).content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(result));
    }

}
