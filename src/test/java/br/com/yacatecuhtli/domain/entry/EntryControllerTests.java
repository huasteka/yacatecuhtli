package br.com.yacatecuhtli.domain.entry;

import br.com.yacatecuhtli.core.port.ConverterPort;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import br.com.yacatecuhtli.core.AbstractControllerSpec;
import br.com.yacatecuhtli.core.json.JsonPagedResponse;
import br.com.yacatecuhtli.core.json.JsonResponseFactory;
import br.com.yacatecuhtli.core.json.JsonResponseMetadata;
import br.com.yacatecuhtli.template.EntryTemplateLoader;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;

@WebMvcTest(value = EntryController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = ConverterPort.class))
@AutoConfigureMockMvc(addFilters = false)
public class EntryControllerTests extends AbstractControllerSpec {

    @MockitoBean
    protected EntryService entryService;

    @Test
    public void shouldSendPostRequestToDeposit() throws Exception {
        EntryJson payload = createObject(EntryJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
        BDDMockito.given(this.entryService.deposit(payload)).willReturn(payload);
        String json = getJsonMapper().writeValueAsString(payload);
        String result = getJsonMapper().writeValueAsString(JsonResponseFactory.create(payload));
        this.getMvc().perform(MockMvcRequestBuilders.post("/api/entries/deposit").contentType(getContentType()).content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.content().json(result));
    }

    @Test
    public void shouldSendPostRequestToWithdraw() throws Exception {
        EntryJson payload = createObject(EntryJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE);
        BDDMockito.given(this.entryService.withdraw(payload)).willReturn(payload);
        String json = getJsonMapper().writeValueAsString(payload);
        String result = getJsonMapper().writeValueAsString(JsonResponseFactory.create(payload));
        this.getMvc().perform(MockMvcRequestBuilders.post("/api/entries/withdraw").contentType(getContentType()).content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.content().json(result));
    }

    @Test
    public void shouldSendGetRequestWithPagination() throws Exception {
        List<EntryJson> entryList = createObjectList(EntryJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE, 15);
        JsonPagedResponse<EntryJson> result = new JsonPagedResponse<>(entryList.subList(10, 14), new JsonResponseMetadata(10, 1, 2, 15L));
        BDDMockito.given(this.entryService.findByAccount(1, PageRequest.of(1, 10))).willReturn(result);
        String json = getJsonMapper().writeValueAsString(JsonResponseFactory.create(result));
        MockHttpServletRequestBuilder request = MockMvcRequestBuilders.get("/api/entries/accounts/{accountId}", 1)
                .contentType(getContentType())
                .param("currentPage", "1");
        this.getMvc().perform(request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(json));
    }

    @Test
    public void shouldSendGetRequestWithCode() throws Exception {
        String fixedCode = "THIS1IS2FORTUNE3CODE4";
        List<EntryJson> entryList = createObjectList(EntryJson.class, EntryTemplateLoader.VALID_ENTRY_TEMPLATE, 10);
        String json = getJsonMapper().writeValueAsString(JsonResponseFactory.create(entryList));
        BDDMockito.given(this.entryService.findByCode(fixedCode)).willReturn(entryList);
        this.getMvc().perform(MockMvcRequestBuilders.get("/api/entries/search-code/{entryCode}", fixedCode).contentType(getContentType()))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.content().json(json));
    }

}
