package cm.lightway.utilisateurs.audit.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.audit.infrastructure.persistence.entities.ProcessedEventModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface ProcessedEventJpaRepository extends JpaRepository<ProcessedEventModel, UUID> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "INSERT INTO processed_events (event_id, processed_at) VALUES (:id, :at) ON CONFLICT (event_id) DO NOTHING", nativeQuery = true)
    int insertIgnore(@Param("id") UUID id, @Param("at") Instant at);
}
