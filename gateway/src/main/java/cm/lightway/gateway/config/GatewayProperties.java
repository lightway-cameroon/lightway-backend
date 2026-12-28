package cm.lightway.gateway.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "lightway")
public record GatewayProperties(
        String authUrl,
        String usersUrl,
        String navigationUrl,
        String jwksUrl,
        String jwtIssuer,
        String jwtAudience,
        int timeoutMs,
        List<String> corsOrigins,
        int maxQueryDepth,
        int maxQueryComplexity) {}
