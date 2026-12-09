package cm.lightway.utilisateurs.user.domain.entities;

import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;
import cm.lightway.utilisateurs.user.domain.enums.Role;
import cm.lightway.utilisateurs.user.domain.exceptions.ForbiddenOperationException;
import cm.lightway.utilisateurs.user.domain.services.AccountStatusPolicy;
import cm.lightway.utilisateurs.user.domain.valueobjects.Email;
import cm.lightway.utilisateurs.user.domain.valueobjects.PersonName;
import cm.lightway.utilisateurs.user.domain.valueobjects.PhoneNumber;
import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;

import java.time.Instant;
import java.util.UUID;

public final class User {

    private static final PersonName ANONYMIZED_NAME = new PersonName("Anonymise");

    private final UUID id;
    private Email email;
    private PersonName name;
    private PhoneNumber phone;
    private Role role;
    private AccountStatus status;
    private String suspensionReason;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;

    private User(
            UUID id,
            Email email,
            PersonName name,
            PhoneNumber phone,
            Role role,
            AccountStatus status,
            String suspensionReason,
            Instant createdAt,
            Instant updatedAt,
            Instant deletedAt
    ) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.phone = phone;
        this.role = role;
        this.status = status;
        this.suspensionReason = suspensionReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static User create(
            UUID id,
            Email email,
            PersonName name,
            PhoneNumber phone,
            Role role,
            Instant now
    ) {
        if (role == null) {
            throw new DomainValidationException("Le rôle est obligatoire");
        }
        return new User(id, email, name, phone, role, AccountStatus.ACTIF, null, now, now, null);
    }

    public static User restore(
            UUID id,
            Email email,
            PersonName name,
            PhoneNumber phone,
            Role role,
            AccountStatus status,
            String suspensionReason,
            Instant createdAt,
            Instant updatedAt,
            Instant deletedAt
    ) {
        return new User(id, email, name, phone, role, status, suspensionReason, createdAt, updatedAt, deletedAt);
    }

    public boolean changeProfile(PersonName newName, PhoneNumber newPhone, Instant now) {
        if (status != AccountStatus.ACTIF) {
            throw new ForbiddenOperationException("Le profil n'est modifiable que pour un compte actif");
        }
        boolean nameChanged = !name.equals(newName);
        boolean phoneChanged = (phone == null && newPhone != null)
                || (phone != null && !phone.equals(newPhone));
        if (!nameChanged && !phoneChanged) {
            return false;
        }
        this.name = newName;
        this.phone = newPhone;
        this.updatedAt = now;
        return true;
    }

    public void assignRole(Role newRole, Instant now) {
        if (newRole == null) {
            throw new DomainValidationException("Le rôle est obligatoire");
        }
        if (status == AccountStatus.SUPPRIME) {
            throw new ForbiddenOperationException("Un compte supprimé ne peut pas changer de rôle");
        }
        this.role = newRole;
        this.updatedAt = now;
    }

    public AccountStatus suspend(UUID actorId, String reason, Instant now) {
        AccountStatusPolicy.assertCanSuspend(id, status, actorId);
        String normalizedReason = normalizeReason(reason);
        AccountStatus previous = status;
        this.status = AccountStatus.SUSPENDU;
        this.suspensionReason = normalizedReason;
        this.updatedAt = now;
        return previous;
    }

    public AccountStatus reactivate(UUID actorId, Instant now) {
        AccountStatusPolicy.assertCanReactivate(id, status, actorId);
        AccountStatus previous = status;
        this.status = AccountStatus.ACTIF;
        this.suspensionReason = null;
        this.updatedAt = now;
        return previous;
    }

    public AccountStatus anonymize(UUID actorId, boolean compensation, Instant now) {
        AccountStatusPolicy.assertCanDelete(id, status, actorId, compensation);
        AccountStatus previous = status;
        this.email = anonymizedEmail(id);
        this.name = ANONYMIZED_NAME;
        this.phone = null;
        this.suspensionReason = null;
        this.status = AccountStatus.SUPPRIME;
        this.deletedAt = now;
        this.updatedAt = now;
        return previous;
    }

    public static Email anonymizedEmail(UUID userId) {
        return new Email("deleted+" + userId + "@anonymized.invalid");
    }

    private static String normalizeReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new DomainValidationException("Le motif de suspension est obligatoire");
        }
        String normalized = reason.trim().replaceAll("\\s+", " ");
        if (normalized.length() > 500) {
            throw new DomainValidationException("Le motif de suspension dépasse 500 caractères");
        }
        return normalized;
    }

    public UUID id() {
        return id;
    }

    public Email email() {
        return email;
    }

    public PersonName name() {
        return name;
    }

    public PhoneNumber phone() {
        return phone;
    }

    public Role role() {
        return role;
    }

    public AccountStatus status() {
        return status;
    }

    public String suspensionReason() {
        return suspensionReason;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public Instant deletedAt() {
        return deletedAt;
    }
}
