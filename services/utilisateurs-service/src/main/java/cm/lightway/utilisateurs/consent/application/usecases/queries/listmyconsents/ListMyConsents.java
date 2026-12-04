package cm.lightway.utilisateurs.consent.application.usecases.queries.listmyconsents;

import cm.lightway.utilisateurs.consent.application.ConsentState;
import cm.lightway.utilisateurs.consent.domain.entities.Consent;
import cm.lightway.utilisateurs.consent.domain.entities.ConsentSubject;
import cm.lightway.utilisateurs.consent.domain.enums.ConsentPurpose;
import cm.lightway.utilisateurs.consent.domain.exceptions.ConsentForbiddenException;
import cm.lightway.utilisateurs.consent.domain.exceptions.SubjectNotFoundException;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentRepository;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentSubjectRepository;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class ListMyConsents {

    private final ConsentSubjectRepository subjects;
    private final ConsentRepository consents;

    public ListMyConsents(ConsentSubjectRepository subjects, ConsentRepository consents) {
        this.subjects = subjects;
        this.consents = consents;
    }

    public ListMyConsentsOutput execute(ListMyConsentsInput input) {
        ConsentSubject subject = subjects.findByUserId(input.userId())
                .orElseThrow(SubjectNotFoundException::new);
        if (!subject.canConsent()) {
            throw new ConsentForbiddenException();
        }
        List<Consent> history = consents.findByUserId(input.userId());
        List<ConsentState> states = Arrays.stream(ConsentPurpose.values())
                .map(purpose -> latest(history, purpose)
                        .map(consent -> new ConsentState(
                                purpose.name(),
                                consent.accepted(),
                                consent.textVersion(),
                                consent.decidedAt()
                        ))
                        .orElseGet(() -> new ConsentState(purpose.name(), null, null, null)))
                .toList();
        return new ListMyConsentsOutput(states);
    }

    private static Optional<Consent> latest(List<Consent> history, ConsentPurpose purpose) {
        return history.stream()
                .filter(consent -> consent.purpose() == purpose)
                .max(Comparator.comparing(Consent::decidedAt).thenComparing(Consent::id));
    }
}
