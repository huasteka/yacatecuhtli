package br.com.yacatecuhtli.domain.order;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** Anything thrown here sends the message to finance.orders.dead, to be looked at by hand. */
@Component
public class OrderListener {

    static final String QUEUE = "finance.orders";

    private final OrderEntryService orderEntryService;

    private final JsonMapper jsonMapper;

    public OrderListener(OrderEntryService orderEntryService, JsonMapper jsonMapper) {
        this.orderEntryService = orderEntryService;
        this.jsonMapper = jsonMapper;
    }

    // huitzilopochtli declares the same names and arguments: change them together
    @Bean
    static Declarables orderTopology() {
        TopicExchange orders = new TopicExchange("huasteka.orders");
        DirectExchange deadLetters = new DirectExchange("huasteka.dead");
        Queue queue = QueueBuilder.durable(QUEUE)
                .deadLetterExchange(deadLetters.getName())
                .deadLetterRoutingKey(QUEUE)
                .build();
        Queue dead = QueueBuilder.durable(QUEUE + ".dead").build();
        return new Declarables(orders, deadLetters, queue, dead,
                BindingBuilder.bind(queue).to(orders).with("sales.#"),
                BindingBuilder.bind(dead).to(deadLetters).with(QUEUE));
    }

    @RabbitListener(queues = QUEUE)
    void onOrder(byte[] body) {
        orderEntryService.handle(jsonMapper.readValue(body, OrderMessage.class));
    }

}
