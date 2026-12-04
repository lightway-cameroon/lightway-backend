package cm.lightway.auth.support;

import cm.lightway.auth.session.application.gateways.JwtSigner;

import java.time.Instant;
import java.util.UUID;

public class FakeJwtSigner implements JwtSigner {

    @Override
    public String signAccessToken(UUID userId, String role, Instant issuedAt, Instant expiresAt) {
        return "jwt:" + userId + ":" + role + ":" + issuedAt.getEpochSecond();
    }

    @Override
    public int accessTokenTtlSeconds() {
        return 900;
    }
}
