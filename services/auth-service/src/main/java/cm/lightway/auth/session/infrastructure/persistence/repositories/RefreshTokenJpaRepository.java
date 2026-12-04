package cm.lightway.auth.session.infrastructure.persistence.repositories;

import cm.lightway.auth.session.infrastructure.persistence.entities.RefreshTokenPersistenceModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenPersistenceModel, UUID> {

    Optional<RefreshTokenPersistenceModel> findByTokenHash(String tokenHash);

    @Modifying
    @Query("update RefreshTokenPersistenceModel t set t.revokedAt = :revokedAt "
            + "where t.familyId = :familyId and t.revokedAt is null")
    void revokeFamily(@Param("familyId") UUID familyId, @Param("revokedAt") Instant revokedAt);

    @Modifying
    @Query("update RefreshTokenPersistenceModel t set t.revokedAt = :revokedAt "
            + "where t.userId = :userId and t.revokedAt is null")
    void revokeAllForUser(@Param("userId") UUID userId, @Param("revokedAt") Instant revokedAt);

    @Modifying
    @Query("delete from RefreshTokenPersistenceModel t "
            + "where t.expiresAt < :cutoff or (t.revokedAt is not null and t.revokedAt < :cutoff)")
    long deleteExpiredOrRevokedBefore(@Param("cutoff") Instant cutoff);
}
