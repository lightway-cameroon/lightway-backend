package cm.lightway.auth.shared.infrastructure.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AuthProperties(
        String internalToken,
        String usersBaseUrl,
        int usersTimeoutMs,
        JwtProperties jwt,
        RateLimitProperties rateLimit,
        BootstrapProperties bootstrap,
        MailProperties mail,
        RabbitProperties rabbit
) {
    public record JwtProperties(
            String issuer,
            String audience,
            int accessTokenTtlSeconds,
            String privateKeyFile,
            String keyId,
            boolean requireExplicitKey
    ) {
    }

    public record RateLimitProperties(
            boolean enabled,
            int maxRequests,
            int windowSeconds
    ) {
    }

    public record BootstrapProperties(
            String adminEmail,
            String adminName,
            String adminPassword
    ) {
    }

    public record MailProperties(
            boolean enabled,
            String from,
            String resetBaseUrl
    ) {
    }

    public record RabbitProperties(
            String exchange
    ) {
    }
}
