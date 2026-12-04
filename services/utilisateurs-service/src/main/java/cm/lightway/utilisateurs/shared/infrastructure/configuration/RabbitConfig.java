package cm.lightway.utilisateurs.shared.infrastructure.configuration;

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

    public static final String AUTH_EVENTS_QUEUE = "utilisateurs.auth-events";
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
    Queue authEventsQueue() {
        return QueueBuilder.durable(AUTH_EVENTS_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(AUTH_EVENTS_QUEUE)
                .build();
    }

    @Bean
    Queue authEventsDeadLetterQueue() {
        return QueueBuilder.durable(AUTH_EVENTS_QUEUE + ".dlq").build();
    }

    @Bean
    Binding authEventsBinding(Queue authEventsQueue, TopicExchange lightwayEvents) {
        return BindingBuilder.bind(authEventsQueue).to(lightwayEvents).with("auth.*");
    }

    @Bean
    Binding authEventsDeadLetterBinding(Queue authEventsDeadLetterQueue, TopicExchange deadLetterExchange) {
        return BindingBuilder.bind(authEventsDeadLetterQueue).to(deadLetterExchange).with(AUTH_EVENTS_QUEUE);
    }

    @Bean
    MessageConverter jacksonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }
}
