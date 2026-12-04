package cm.lightway.utilisateurs.consent.domain.repositories;

import cm.lightway.utilisateurs.consent.domain.entities.ConsentSubject;

import java.util.Optional;
import java.util.UUID;

public interface ConsentSubjectRepository {

    Optional<ConsentSubject> findByUserId(UUID userId);

    void save(ConsentSubject subject);
}
