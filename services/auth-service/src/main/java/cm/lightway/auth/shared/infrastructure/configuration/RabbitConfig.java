package cm.lightway.auth.shared.infrastructure.configuration;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitConfig {

    public static final String USER_EVENTS_QUEUE = "auth.user-events";
    public static final String DEAD_LETTER_EXCHANGE = "lightway.events.dlx";

    @Bean
    TopicExchange lightwayEvents(@Value("${app.rabbit.exchange}") String exchange) {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    TopicExchange deadLetterExchange() {
        return new TopicExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue userEventsQueue() {
        return QueueBuilder.durable(USER_EVENTS_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(USER_EVENTS_QUEUE)
                .build();
    }

    @Bean
    Queue userEventsDeadLetterQueue() {
        return QueueBuilder.durable(USER_EVENTS_QUEUE + ".dlq").build();
    }

    @Bean
    Binding userStatusChangedBinding(Queue userEventsQueue, TopicExchange lightwayEvents) {
        return BindingBuilder.bind(userEventsQueue).to(lightwayEvents).with("user.status-changed");
    }

    @Bean
    Binding userDeletedBinding(Queue userEventsQueue, TopicExchange lightwayEvents) {
        return BindingBuilder.bind(userEventsQueue).to(lightwayEvents).with("user.deleted");
    }

    @Bean
    Binding userEventsDeadLetterBinding(Queue userEventsDeadLetterQueue, TopicExchange deadLetterExchange) {
        return BindingBuilder.bind(userEventsDeadLetterQueue).to(deadLetterExchange).with(USER_EVENTS_QUEUE);
    }

    @Bean
    MessageConverter jacksonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }
}
