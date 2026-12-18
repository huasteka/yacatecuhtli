package br.com.yacatecuhtli.domain.order;

import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

/**
 * What puts a message in finance.orders.dead: the listener throws, and the container does not requeue.
 * The broker's own dead-lettering is checked against a running stack with db-migration/dead-letters.sh.
 */
public class OrderListenerTests {

    private final OrderEntryService service = mock(OrderEntryService.class);

    private final OrderListener listener = new OrderListener(service, JsonMapper.builder().build());

    @Test
    public void shouldRejectABodyThatIsNotAnOrder() {
        assertThrows(JacksonException.class, () -> listener.onOrder("not json".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    public void shouldRejectAnOrderTheServiceRefuses() {
        doThrow(new IllegalStateException("refused")).when(service).handle(any());

        byte[] body = "{\"type\":\"sale\",\"action\":\"created\",\"id\":1}".getBytes(StandardCharsets.UTF_8);

        assertThrows(IllegalStateException.class, () -> listener.onOrder(body));
    }

    @Test
    public void shouldNeverPutARejectedMessageBackOnTheQueue() throws IOException {
        // the test resources shadow the classpath copy, so read the file the image is built with
        Properties main = new Properties();
        try (Reader reader = Files.newBufferedReader(Path.of("src/main/resources/application.properties"))) {
            main.load(reader);
        }

        assertEquals("false", main.getProperty("spring.rabbitmq.listener.simple.default-requeue-rejected"));
    }

}
