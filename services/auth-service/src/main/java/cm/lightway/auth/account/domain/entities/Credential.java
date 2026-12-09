package cm.lightway.auth.account.domain.entities;

import cm.lightway.auth.account.domain.enums.AccountStatus;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.valueobjects.PasswordHash;
import cm.lightway.auth.shared.domain.valueobjects.Email;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Credential {

    private final UUID userId;
    private final Email email;
    private PasswordHash passwordHash;
    private final Role role;
    private AccountStatus status;
    private int failedAttempts;
    private Instant lockedUntil;
    private final Instant createdAt;
    private Instant updatedAt;

    private Credential(
            UUID userId,
            Email email,
            PasswordHash passwordHash,
            Role role,
            AccountStatus status,
            int failedAttempts,
            Instant lockedUntil,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.userId = Objects.requireNonNull(userId, "userId obligatoire");
        this.email = Objects.requireNonNull(email, "email obligatoire");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash obligatoire");
        this.role = Objects.requireNonNull(role, "role obligatoire");
        this.status = Objects.requireNonNull(status, "status obligatoire");
        this.failedAttempts = Math.max(0, failedAttempts);
        this.lockedUntil = lockedUntil;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt obligatoire");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt obligatoire");
    }

    public static Credential create(
            UUID userId,
            Email email,
            PasswordHash passwordHash,
            Role role,
            Instant now
    ) {
        return new Credential(userId, email, passwordHash, role, AccountStatus.ACTIF, 0, null, now, now);
    }

    public static Credential reconstitute(
            UUID userId,
            Email email,
            PasswordHash passwordHash,
            Role role,
            AccountStatus status,
            int failedAttempts,
            Instant lockedUntil,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new Credential(
                userId, email, passwordHash, role, status, failedAttempts, lockedUntil, createdAt, updatedAt
        );
    }

    public boolean syncStatus(AccountStatus newStatus, Instant eventOccurredAt) {
        Objects.requireNonNull(newStatus, "newStatus obligatoire");
        if (eventOccurredAt != null && eventOccurredAt.isBefore(updatedAt)) {
            return false;
        }
        if (this.status == AccountStatus.SUPPRIME && newStatus != AccountStatus.SUPPRIME) {
            return false;
        }
        this.status = newStatus;
        this.updatedAt = eventOccurredAt != null ? eventOccurredAt : this.updatedAt;
        return true;
    }

    public void recordFailedAttempt(int newFailedAttempts, Instant lockUntil, Instant now) {
        this.failedAttempts = newFailedAttempts;
        this.lockedUntil = lockUntil;
        this.updatedAt = now;
    }

    public void resetFailedAttempts(Instant now) {
        this.failedAttempts = 0;
        this.lockedUntil = null;
        this.updatedAt = now;
    }

    public Credential withRole(Role newRole, Instant now) {
        return reconstitute(
                userId,
                email,
                passwordHash,
                Objects.requireNonNull(newRole, "role obligatoire"),
                status,
                failedAttempts,
                lockedUntil,
                createdAt,
                Objects.requireNonNull(now, "updatedAt obligatoire")
        );
    }

    public void changePassword(PasswordHash newPasswordHash, Instant now) {
        this.passwordHash = Objects.requireNonNull(newPasswordHash, "newPasswordHash obligatoire");
        this.failedAttempts = 0;
        this.lockedUntil = null;
        this.updatedAt = now;
    }

    public UUID userId() {
        return userId;
    }

    public Email email() {
        return email;
    }

    public PasswordHash passwordHash() {
        return passwordHash;
    }

    public Role role() {
        return role;
    }

    public AccountStatus status() {
        return status;
    }

    public int failedAttempts() {
        return failedAttempts;
    }

    public Instant lockedUntil() {
        return lockedUntil;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
