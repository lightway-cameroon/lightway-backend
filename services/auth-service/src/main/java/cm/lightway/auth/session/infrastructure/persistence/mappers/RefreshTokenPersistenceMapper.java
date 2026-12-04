package cm.lightway.auth.session.infrastructure.persistence.mappers;

import cm.lightway.auth.session.domain.entities.RefreshToken;
import cm.lightway.auth.session.domain.valueobjects.TokenHash;
import cm.lightway.auth.session.infrastructure.persistence.entities.RefreshTokenPersistenceModel;

public final class RefreshTokenPersistenceMapper {

    private RefreshTokenPersistenceMapper() {
    }

    public static RefreshToken toDomain(RefreshTokenPersistenceModel model) {
        return RefreshToken.reconstitute(
                model.getId(),
                model.getUserId(),
                model.getFamilyId(),
                TokenHash.of(model.getTokenHash()),
                model.getExpiresAt(),
                model.getUsedAt(),
                model.getRevokedAt(),
                model.getCreatedAt()
        );
    }

    public static RefreshTokenPersistenceModel toModel(RefreshToken token) {
        RefreshTokenPersistenceModel model = new RefreshTokenPersistenceModel();
        model.setId(token.id());
        model.setUserId(token.userId());
        model.setFamilyId(token.familyId());
        model.setTokenHash(token.tokenHash().value());
        model.setExpiresAt(token.expiresAt());
        model.setUsedAt(token.usedAt());
        model.setRevokedAt(token.revokedAt());
        model.setCreatedAt(token.createdAt());
        return model;
    }
}
