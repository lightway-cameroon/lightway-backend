package cm.lightway.auth.passwordreset.infrastructure.persistence.repositories;

import cm.lightway.auth.passwordreset.infrastructure.persistence.entities.PasswordResetTokenPersistenceModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenJpaRepository extends JpaRepository<PasswordResetTokenPersistenceModel, UUID> {

    Optional<PasswordResetTokenPersistenceModel> findByTokenHash(String tokenHash);

    @Modifying
    @Query("update PasswordResetTokenPersistenceModel t set t.usedAt = :usedAt "
            + "where t.userId = :userId and t.usedAt is null")
    void markAllPendingUsedForUser(@Param("userId") UUID userId, @Param("usedAt") Instant usedAt);

    void deleteByUserId(UUID userId);

    @Modifying
    @Query("delete from PasswordResetTokenPersistenceModel t "
            + "where t.expiresAt < :cutoff or (t.usedAt is not null and t.usedAt < :cutoff)")
    long deleteExpiredOrUsedBefore(@Param("cutoff") Instant cutoff);
}
