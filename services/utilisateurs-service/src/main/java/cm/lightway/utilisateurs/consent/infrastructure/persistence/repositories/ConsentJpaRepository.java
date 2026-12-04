package cm.lightway.utilisateurs.consent.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.consent.infrastructure.persistence.entities.ConsentPersistenceModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ConsentJpaRepository extends JpaRepository<ConsentPersistenceModel, UUID> {

    List<ConsentPersistenceModel> findByUserId(UUID userId);
}
