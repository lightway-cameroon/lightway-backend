package cm.lightway.auth.session.infrastructure.persistence.repositories;

import cm.lightway.auth.session.domain.entities.RefreshToken;
import cm.lightway.auth.session.domain.repositories.RefreshTokenRepository;
import cm.lightway.auth.session.infrastructure.persistence.mappers.RefreshTokenPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RefreshTokenRepositoryImpl implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpa;

    public RefreshTokenRepositoryImpl(RefreshTokenJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public RefreshToken save(RefreshToken token) {
        return RefreshTokenPersistenceMapper.toDomain(
                jpa.save(RefreshTokenPersistenceMapper.toModel(token))
        );
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return jpa.findByTokenHash(tokenHash).map(RefreshTokenPersistenceMapper::toDomain);
    }

    @Override
    public void revokeFamily(UUID familyId, Instant revokedAt) {
        jpa.revokeFamily(familyId, revokedAt);
    }

    @Override
    public void revokeAllForUser(UUID userId, Instant revokedAt) {
        jpa.revokeAllForUser(userId, revokedAt);
    }

    @Override
    public long deleteExpiredOrRevokedBefore(Instant cutoff) {
        return jpa.deleteExpiredOrRevokedBefore(cutoff);
    }
}
