package cm.lightway.auth.session.domain.repositories;

import cm.lightway.auth.session.domain.entities.RefreshToken;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken token);

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    void revokeFamily(UUID familyId, Instant revokedAt);

    void revokeAllForUser(UUID userId, Instant revokedAt);

    long deleteExpiredOrRevokedBefore(Instant cutoff);
}
