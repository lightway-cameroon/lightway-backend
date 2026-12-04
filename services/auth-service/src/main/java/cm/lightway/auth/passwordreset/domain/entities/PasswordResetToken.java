package cm.lightway.auth.passwordreset.domain.entities;

import cm.lightway.auth.shared.domain.exception.DomainValidationException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class PasswordResetToken {

    private final UUID id;
    private final UUID userId;
    private final String tokenHash;
    private final Instant expiresAt;
    private Instant usedAt;
    private final Instant createdAt;

    private PasswordResetToken(
            UUID id,
            UUID userId,
            String tokenHash,
            Instant expiresAt,
            Instant usedAt,
            Instant createdAt
    ) {
        if (tokenHash == null || tokenHash.isBlank()) {
            throw new DomainValidationException("L'empreinte du jeton de réinitialisation est obligatoire");
        }
        this.id = Objects.requireNonNull(id, "id obligatoire");
        this.userId = Objects.requireNonNull(userId, "userId obligatoire");
        this.tokenHash = tokenHash;
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt obligatoire");
        this.usedAt = usedAt;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt obligatoire");
    }

    public static PasswordResetToken create(
            UUID userId,
            String tokenHash,
            Instant expiresAt,
            Instant now
    ) {
        return new PasswordResetToken(UUID.randomUUID(), userId, tokenHash, expiresAt, null, now);
    }

    public static PasswordResetToken reconstitute(
            UUID id,
            UUID userId,
            String tokenHash,
            Instant expiresAt,
            Instant usedAt,
            Instant createdAt
    ) {
        return new PasswordResetToken(id, userId, tokenHash, expiresAt, usedAt, createdAt);
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    public boolean isExpiredAt(Instant now) {
        return !expiresAt.isAfter(now);
    }

    public void markUsed(Instant now) {
        this.usedAt = Objects.requireNonNull(now, "now obligatoire");
    }

    public UUID id() {
        return id;
    }

    public UUID userId() {
        return userId;
    }

    public String tokenHash() {
        return tokenHash;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public Instant usedAt() {
        return usedAt;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
