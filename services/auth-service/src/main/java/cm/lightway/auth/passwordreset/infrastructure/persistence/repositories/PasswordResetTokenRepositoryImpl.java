package cm.lightway.auth.passwordreset.infrastructure.persistence.repositories;

import cm.lightway.auth.passwordreset.domain.entities.PasswordResetToken;
import cm.lightway.auth.passwordreset.domain.repositories.PasswordResetTokenRepository;
import cm.lightway.auth.passwordreset.infrastructure.persistence.mappers.PasswordResetTokenPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PasswordResetTokenRepositoryImpl implements PasswordResetTokenRepository {

    private final PasswordResetTokenJpaRepository jpa;

    public PasswordResetTokenRepositoryImpl(PasswordResetTokenJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public PasswordResetToken save(PasswordResetToken token) {
        return PasswordResetTokenPersistenceMapper.toDomain(
                jpa.save(PasswordResetTokenPersistenceMapper.toModel(token))
        );
    }

    @Override
    public Optional<PasswordResetToken> findByTokenHash(String tokenHash) {
        return jpa.findByTokenHash(tokenHash).map(PasswordResetTokenPersistenceMapper::toDomain);
    }

    @Override
    public void markAllPendingUsedForUser(UUID userId, Instant usedAt) {
        jpa.markAllPendingUsedForUser(userId, usedAt);
    }

    @Override
    public void deleteByUserId(UUID userId) {
        jpa.deleteByUserId(userId);
    }

    @Override
    public long deleteExpiredOrUsedBefore(Instant cutoff) {
        return jpa.deleteExpiredOrUsedBefore(cutoff);
    }
}
