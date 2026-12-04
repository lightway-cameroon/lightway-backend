package cm.lightway.auth.session.application.services;

import cm.lightway.auth.session.application.gateways.JwtSigner;
import cm.lightway.auth.session.domain.entities.RefreshToken;
import cm.lightway.auth.session.domain.repositories.RefreshTokenRepository;
import cm.lightway.auth.session.domain.valueobjects.TokenHash;
import cm.lightway.auth.shared.application.IssuedTokens;
import cm.lightway.auth.shared.application.OpaqueTokenGenerator;
import cm.lightway.auth.shared.application.SessionRevoker;
import cm.lightway.auth.shared.application.TokenIssuer;
import cm.lightway.auth.shared.domain.security.Sha256;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class SessionTokenService implements TokenIssuer, SessionRevoker {

    public static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(14);

    private final RefreshTokenRepository refreshTokens;
    private final JwtSigner jwtSigner;
    private final OpaqueTokenGenerator tokenGenerator;
    private final Clock clock;

    public SessionTokenService(
            RefreshTokenRepository refreshTokens,
            JwtSigner jwtSigner,
            OpaqueTokenGenerator tokenGenerator,
            Clock clock
    ) {
        this.refreshTokens = refreshTokens;
        this.jwtSigner = jwtSigner;
        this.tokenGenerator = tokenGenerator;
        this.clock = clock;
    }

    @Override
    public IssuedTokens issueFor(UUID userId, String role) {
        return issueInFamily(userId, role, UUID.randomUUID());
    }

    public IssuedTokens issueInFamily(UUID userId, String role, UUID familyId) {
        Instant now = clock.instant();
        String rawRefreshToken = tokenGenerator.generate();
        TokenHash hash = TokenHash.of(Sha256.hash(rawRefreshToken));
        RefreshToken refreshToken = RefreshToken.create(
                userId,
                familyId,
                hash,
                now.plus(REFRESH_TOKEN_TTL),
                now
        );
        refreshTokens.save(refreshToken);

        int ttlSeconds = jwtSigner.accessTokenTtlSeconds();
        String accessToken = jwtSigner.signAccessToken(userId, role, now, now.plusSeconds(ttlSeconds));
        return new IssuedTokens(accessToken, rawRefreshToken, ttlSeconds);
    }

    @Override
    public void revokeAllForUser(UUID userId, Instant revokedAt) {
        refreshTokens.revokeAllForUser(userId, revokedAt);
    }
}
