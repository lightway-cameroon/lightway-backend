package cm.lightway.auth.session.application.gateways;

import java.time.Instant;
import java.util.UUID;

public interface JwtSigner {

    String signAccessToken(UUID userId, String role, Instant issuedAt, Instant expiresAt);

    int accessTokenTtlSeconds();
}
