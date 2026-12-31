package cm.lightway.navigation_service.scoring.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.RulesVersionModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RulesVersionJpaRepository extends JpaRepository<RulesVersionModel, UUID> {
    Optional<RulesVersionModel> findFirstByStatus(RulesVersionStatus status);

    List<RulesVersionModel> findAllByOrderByVersionNumberDesc();

    @Query("select coalesce(max(v.versionNumber), 0) from RulesVersionModel v")
    int findMaxVersionNumber();
}
