package br.com.yacatecuhtli.core;

import tools.jackson.databind.json.JsonMapper;
import br.com.yacatecuhtli.AbstractApplicationSpec;
import br.com.yacatecuhtli.core.message.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.Charset;

public abstract class AbstractControllerSpec extends AbstractApplicationSpec {

    protected MediaType contentType = new MediaType(MediaType.APPLICATION_JSON.getType(), MediaType.APPLICATION_JSON.getSubtype(), Charset.defaultCharset());

    @MockitoBean
    protected MessageService messageService;

    @Autowired
    protected MockMvc mvc;

    // The application's mapper, so expected payloads are serialized the way responses are
    @Autowired
    protected JsonMapper jsonMapper;

    protected JsonMapper getJsonMapper() {
        return jsonMapper;
    }

    protected MediaType getContentType() {
        return contentType;
    }

    protected MockMvc getMvc() {
        return mvc;
    }

}
