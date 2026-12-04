package cm.lightway.auth.support;

import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.account.domain.valueobjects.PasswordHash;
import cm.lightway.auth.shared.application.CredentialAccess;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public class InMemoryCredentialAccess implements CredentialAccess {

    private final CredentialRepository credentials;

    public InMemoryCredentialAccess(CredentialRepository credentials) {
        this.credentials = credentials;
    }

    @Override
    public Optional<CredentialView> findByEmail(String normalizedEmail) {
        return credentials.findByEmail(normalizedEmail).map(InMemoryCredentialAccess::toView);
    }

    @Override
    public Optional<CredentialView> findByUserId(UUID userId) {
        return credentials.findByUserId(userId).map(InMemoryCredentialAccess::toView);
    }

    @Override
    public void recordFailedAttempt(UUID userId, int failedAttempts, Instant lockedUntil, Instant updatedAt) {
        credentials.findByUserId(userId).ifPresent(credential -> {
            credential.recordFailedAttempt(failedAttempts, lockedUntil, updatedAt);
            credentials.save(credential);
        });
    }

    @Override
    public void resetFailedAttempts(UUID userId, Instant updatedAt) {
        credentials.findByUserId(userId).ifPresent(credential -> {
            credential.resetFailedAttempts(updatedAt);
            credentials.save(credential);
        });
    }

    @Override
    public void updatePasswordHash(UUID userId, String passwordHash, Instant updatedAt) {
        credentials.findByUserId(userId).ifPresent(credential -> {
            credential.changePassword(PasswordHash.of(passwordHash), updatedAt);
            credentials.save(credential);
        });
    }

    private static CredentialView toView(Credential credential) {
        return new CredentialView(
                credential.userId(),
                credential.email().value(),
                credential.passwordHash().value(),
                credential.role().name(),
                credential.status().name(),
                credential.failedAttempts(),
                credential.lockedUntil()
        );
    }
}
