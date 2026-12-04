package cm.lightway.utilisateurs.consent.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.consent.infrastructure.persistence.entities.ConsentSubjectModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ConsentSubjectJpaRepository extends JpaRepository<ConsentSubjectModel, UUID> {
}
