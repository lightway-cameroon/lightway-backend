package cm.lightway.utilisateurs.consent.domain.repositories;

import cm.lightway.utilisateurs.consent.domain.entities.Consent;

import java.util.List;
import java.util.UUID;

public interface ConsentRepository {

    void append(Consent consent);

    List<Consent> findByUserId(UUID userId);
}
