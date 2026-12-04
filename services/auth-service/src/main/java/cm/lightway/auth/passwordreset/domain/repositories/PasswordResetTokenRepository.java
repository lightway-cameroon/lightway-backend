package cm.lightway.auth.passwordreset.domain.repositories;

import cm.lightway.auth.passwordreset.domain.entities.PasswordResetToken;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository {

    PasswordResetToken save(PasswordResetToken token);

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    void markAllPendingUsedForUser(UUID userId, Instant usedAt);

    void deleteByUserId(UUID userId);

    long deleteExpiredOrUsedBefore(Instant cutoff);
}
