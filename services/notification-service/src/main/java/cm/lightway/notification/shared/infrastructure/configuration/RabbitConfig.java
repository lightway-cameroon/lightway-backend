package cm.lightway.notification.shared.infrastructure.configuration;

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

    public static final String USER_EVENTS_QUEUE = "notification.user-events";
    public static final String USER_CREATED_ROUTING_KEY = "user.created";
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
    Queue userEventsQueue(@Value("${app.rabbit.user-events-queue:" + USER_EVENTS_QUEUE + "}") String queueName) {
        return QueueBuilder.durable(queueName)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(queueName)
                .build();
    }

    @Bean
    Queue userEventsDeadLetterQueue(
            @Value("${app.rabbit.user-events-queue:" + USER_EVENTS_QUEUE + "}") String queueName
    ) {
        return QueueBuilder.durable(queueName + ".dlq").build();
    }

    @Bean
    Binding userCreatedBinding(Queue userEventsQueue, TopicExchange lightwayEvents) {
        return BindingBuilder.bind(userEventsQueue).to(lightwayEvents).with(USER_CREATED_ROUTING_KEY);
    }

    @Bean
    Binding userEventsDeadLetterBinding(
            Queue userEventsDeadLetterQueue,
            TopicExchange deadLetterExchange,
            @Value("${app.rabbit.user-events-queue:" + USER_EVENTS_QUEUE + "}") String queueName
    ) {
        return BindingBuilder.bind(userEventsDeadLetterQueue).to(deadLetterExchange).with(queueName);
    }

    @Bean
    MessageConverter jacksonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }
}
