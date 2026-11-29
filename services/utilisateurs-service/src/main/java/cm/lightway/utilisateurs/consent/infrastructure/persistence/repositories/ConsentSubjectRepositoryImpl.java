package cm.lightway.utilisateurs.consent.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.consent.domain.entities.ConsentSubject;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentSubjectRepository;
import cm.lightway.utilisateurs.consent.infrastructure.persistence.entities.ConsentSubjectModel;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class ConsentSubjectRepositoryImpl implements ConsentSubjectRepository {

    private final ConsentSubjectJpaRepository jpa;

    public ConsentSubjectRepositoryImpl(ConsentSubjectJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<ConsentSubject> findByUserId(UUID userId) {
        return jpa.findById(userId).map(model -> new ConsentSubject(model.getUserId(), model.getRole(), model.getStatus()));
    }

    @Override
    public void save(ConsentSubject subject) {
        ConsentSubjectModel model = jpa.findById(subject.userId()).orElseGet(ConsentSubjectModel::new);
        model.setUserId(subject.userId());
        model.setRole(subject.role());
        model.setStatus(subject.status());
        jpa.save(model);
    }
}
