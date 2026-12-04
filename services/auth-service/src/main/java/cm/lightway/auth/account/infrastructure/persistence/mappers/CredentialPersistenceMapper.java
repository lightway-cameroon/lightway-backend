package cm.lightway.auth.account.infrastructure.persistence.mappers;

import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.valueobjects.PasswordHash;
import cm.lightway.auth.account.infrastructure.persistence.entities.CredentialPersistenceModel;
import cm.lightway.auth.shared.domain.valueobjects.Email;

public final class CredentialPersistenceMapper {

    private CredentialPersistenceMapper() {
    }

    public static Credential toDomain(CredentialPersistenceModel model) {
        return Credential.reconstitute(
                model.getUserId(),
                Email.of(model.getEmail()),
                PasswordHash.of(model.getPasswordHash()),
                model.getRole(),
                model.getStatus(),
                model.getFailedAttempts(),
                model.getLockedUntil(),
                model.getCreatedAt(),
                model.getUpdatedAt()
        );
    }

    public static CredentialPersistenceModel toModel(Credential credential) {
        CredentialPersistenceModel model = new CredentialPersistenceModel();
        model.setUserId(credential.userId());
        model.setEmail(credential.email().value());
        model.setPasswordHash(credential.passwordHash().value());
        model.setRole(credential.role());
        model.setStatus(credential.status());
        model.setFailedAttempts(credential.failedAttempts());
        model.setLockedUntil(credential.lockedUntil());
        model.setCreatedAt(credential.createdAt());
        model.setUpdatedAt(credential.updatedAt());
        return model;
    }
}
