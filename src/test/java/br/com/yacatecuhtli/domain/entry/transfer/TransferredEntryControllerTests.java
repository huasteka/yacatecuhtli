package br.com.yacatecuhtli.domain.entry.transfer;

import br.com.yacatecuhtli.core.port.ConverterPort;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import br.com.yacatecuhtli.core.AbstractControllerSpec;
import br.com.yacatecuhtli.core.json.JsonResponseFactory;
import br.com.yacatecuhtli.domain.entry.EntryType;
import br.com.yacatecuhtli.template.TransferredEntryTemplateLoader;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.math.BigDecimal;

@WebMvcTest(value = TransferredEntryController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = ConverterPort.class))
@AutoConfigureMockMvc(addFilters = false)
public class TransferredEntryControllerTests extends AbstractControllerSpec {

    @MockitoBean
    private TransferredEntryService transferredEntryService;

    @Test
    public void shouldSendPostRequestToTransfer() throws Exception {
        TransferredEntryJson transferredEntryJson = createObject(TransferredEntryJson.class, TransferredEntryTemplateLoader.VALID_TRANSFERRED_ENTRY_TEMPLATE);
        BigDecimal amount = transferredEntryJson.getSource().getGrossValue();
        transferredEntryJson.getTarget().setGrossValue(amount);
        transferredEntryJson.getTarget().setType(EntryType.getReverseType(transferredEntryJson.getSource().getType()));
        AccountTransferJson payload = new AccountTransferJson(amount, 1, 2, 1);
        String json = getJsonMapper().writeValueAsString(payload);
        BDDMockito.given(transferredEntryService.transfer(payload)).willReturn(transferredEntryJson);
        String result = getJsonMapper().writeValueAsString(JsonResponseFactory.create(transferredEntryJson));
        getMvc().perform(MockMvcRequestBuilders.post("/api/transfers").contentType(getContentType()).content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.content().json(result))
                // dates are part of the API contract: epoch milliseconds, not ISO strings
                .andExpect(MockMvcResultMatchers.jsonPath("$.attributes.transferredAt").isNumber());
    }

}
