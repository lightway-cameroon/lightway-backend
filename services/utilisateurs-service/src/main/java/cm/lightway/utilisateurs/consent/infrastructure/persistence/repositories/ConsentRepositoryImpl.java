package cm.lightway.utilisateurs.consent.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.consent.domain.entities.Consent;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentRepository;
import cm.lightway.utilisateurs.consent.infrastructure.persistence.entities.ConsentPersistenceModel;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class ConsentRepositoryImpl implements ConsentRepository {

    private final ConsentJpaRepository jpa;

    public ConsentRepositoryImpl(ConsentJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void append(Consent consent) {
        if (jpa.existsById(consent.id())) {
            throw new IllegalStateException("Un consentement enregistré ne se modifie pas");
        }
        ConsentPersistenceModel model = new ConsentPersistenceModel();
        model.setId(consent.id());
        model.setUserId(consent.userId());
        model.setPurpose(consent.purpose());
        model.setAccepted(consent.accepted());
        model.setTextVersion(consent.textVersion());
        model.setDecidedAt(consent.decidedAt());
        jpa.save(model);
    }

    @Override
    public List<Consent> findByUserId(UUID userId) {
        return jpa.findByUserId(userId).stream()
                .map(model -> Consent.record(
                        model.getId(),
                        model.getUserId(),
                        model.getPurpose(),
                        model.isAccepted(),
                        model.getTextVersion(),
                        model.getDecidedAt()
                ))
                .toList();
    }
}
