package cm.lightway.auth.shared.application;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface CredentialAccess {

    Optional<CredentialView> findByEmail(String normalizedEmail);

    Optional<CredentialView> findByUserId(UUID userId);

    void recordFailedAttempt(UUID userId, int failedAttempts, Instant lockedUntil, Instant updatedAt);

    void resetFailedAttempts(UUID userId, Instant updatedAt);

    void updatePasswordHash(UUID userId, String passwordHash, Instant updatedAt);

    record CredentialView(
            UUID userId,
            String email,
            String passwordHash,
            String role,
            String status,
            int failedAttempts,
            Instant lockedUntil
    ) {
        public boolean isActive() {
            return "ACTIF".equals(status);
        }

        public boolean isSuspended() {
            return "SUSPENDU".equals(status);
        }

        public boolean isDeleted() {
            return "SUPPRIME".equals(status);
        }

        public boolean isLockedAt(Instant now) {
            return lockedUntil != null && lockedUntil.isAfter(now);
        }
    }
}
