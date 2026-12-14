package br.com.yacatecuhtli.domain.entry.revert;

import br.com.yacatecuhtli.core.port.ConverterPort;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import br.com.yacatecuhtli.core.AbstractControllerSpec;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@WebMvcTest(value = ReversedEntryController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = ConverterPort.class))
@AutoConfigureMockMvc(addFilters = false)
public class RevertedEntryControllerTests extends AbstractControllerSpec {

    private static final Integer MOCK_ENTRY_ID = 1;

    @MockitoBean
    private ReversedEntryService reversedEntryService;

    @Test
    public void shouldSendDeleteRequestToReverse() throws Exception {
        this.getMvc()
                .perform(MockMvcRequestBuilders.delete("/api/entries/{entryId}/reverse", MOCK_ENTRY_ID).contentType(getContentType()))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

}
