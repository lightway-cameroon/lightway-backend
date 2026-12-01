package cm.lightway.auth.passwordreset.infrastructure.persistence.mappers;

import cm.lightway.auth.passwordreset.domain.entities.PasswordResetToken;
import cm.lightway.auth.passwordreset.infrastructure.persistence.entities.PasswordResetTokenPersistenceModel;

public final class PasswordResetTokenPersistenceMapper {

    private PasswordResetTokenPersistenceMapper() {
    }

    public static PasswordResetToken toDomain(PasswordResetTokenPersistenceModel model) {
        return PasswordResetToken.reconstitute(
                model.getId(),
                model.getUserId(),
                model.getTokenHash(),
                model.getExpiresAt(),
                model.getUsedAt(),
                model.getCreatedAt()
        );
    }

    public static PasswordResetTokenPersistenceModel toModel(PasswordResetToken token) {
        PasswordResetTokenPersistenceModel model = new PasswordResetTokenPersistenceModel();
        model.setId(token.id());
        model.setUserId(token.userId());
        model.setTokenHash(token.tokenHash());
        model.setExpiresAt(token.expiresAt());
        model.setUsedAt(token.usedAt());
        model.setCreatedAt(token.createdAt());
        return model;
    }
}
