package cm.lightway.notification.shared.infrastructure.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record NotificationProperties(
        String internalToken,
        MailProperties mail,
        RabbitProperties rabbit
) {
    public record MailProperties(
            boolean enabled,
            String from,
            String fromName,
            String defaultLocale
    ) {
    }

    public record RabbitProperties(
            String exchange,
            String userEventsQueue,
            int processedEventsMaxSize
    ) {
    }
}
