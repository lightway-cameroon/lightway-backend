package cm.lightway.auth.session.domain.entities;

import cm.lightway.auth.session.domain.valueobjects.TokenHash;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class RefreshToken {

    private final UUID id;
    private final UUID userId;
    private final UUID familyId;
    private final TokenHash tokenHash;
    private final Instant expiresAt;
    private Instant usedAt;
    private Instant revokedAt;
    private final Instant createdAt;

    private RefreshToken(
            UUID id,
            UUID userId,
            UUID familyId,
            TokenHash tokenHash,
            Instant expiresAt,
            Instant usedAt,
            Instant revokedAt,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id, "id obligatoire");
        this.userId = Objects.requireNonNull(userId, "userId obligatoire");
        this.familyId = Objects.requireNonNull(familyId, "familyId obligatoire");
        this.tokenHash = Objects.requireNonNull(tokenHash, "tokenHash obligatoire");
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt obligatoire");
        this.usedAt = usedAt;
        this.revokedAt = revokedAt;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt obligatoire");
    }

    public static RefreshToken create(
            UUID userId,
            UUID familyId,
            TokenHash tokenHash,
            Instant expiresAt,
            Instant now
    ) {
        return new RefreshToken(UUID.randomUUID(), userId, familyId, tokenHash, expiresAt, null, null, now);
    }

    public static RefreshToken reconstitute(
            UUID id,
            UUID userId,
            UUID familyId,
            TokenHash tokenHash,
            Instant expiresAt,
            Instant usedAt,
            Instant revokedAt,
            Instant createdAt
    ) {
        return new RefreshToken(id, userId, familyId, tokenHash, expiresAt, usedAt, revokedAt, createdAt);
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpiredAt(Instant now) {
        return !expiresAt.isAfter(now);
    }

    public void markUsed(Instant now) {
        this.usedAt = Objects.requireNonNull(now, "now obligatoire");
    }

    public void revoke(Instant now) {
        if (this.revokedAt == null) {
            this.revokedAt = Objects.requireNonNull(now, "now obligatoire");
        }
    }

    public UUID id() {
        return id;
    }

    public UUID userId() {
        return userId;
    }

    public UUID familyId() {
        return familyId;
    }

    public TokenHash tokenHash() {
        return tokenHash;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public Instant usedAt() {
        return usedAt;
    }

    public Instant revokedAt() {
        return revokedAt;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
