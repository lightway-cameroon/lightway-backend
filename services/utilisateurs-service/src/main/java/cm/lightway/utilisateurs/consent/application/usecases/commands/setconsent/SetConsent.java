package cm.lightway.utilisateurs.consent.application.usecases.commands.setconsent;

import cm.lightway.utilisateurs.consent.application.ConsentState;
import cm.lightway.utilisateurs.consent.domain.entities.Consent;
import cm.lightway.utilisateurs.consent.domain.entities.ConsentSubject;
import cm.lightway.utilisateurs.consent.domain.events.ConsentChanged;
import cm.lightway.utilisateurs.consent.domain.exceptions.ConsentForbiddenException;
import cm.lightway.utilisateurs.consent.domain.exceptions.SubjectNotFoundException;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentRepository;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentSubjectRepository;
import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public final class SetConsent {

    private final ConsentSubjectRepository subjects;
    private final ConsentRepository consents;
    private final DomainEventPublisher events;
    private final Clock clock;

    public SetConsent(
            ConsentSubjectRepository subjects,
            ConsentRepository consents,
            DomainEventPublisher events,
            Clock clock
    ) {
        this.subjects = subjects;
        this.consents = consents;
        this.events = events;
        this.clock = clock;
    }

    public SetConsentOutput execute(SetConsentInput input) {
        ConsentSubject subject = subjects.findByUserId(input.userId())
                .orElseThrow(SubjectNotFoundException::new);
        if (!subject.canConsent()) {
            throw new ConsentForbiddenException();
        }
        Instant now = clock.instant();
        Consent consent = Consent.record(
                UUID.randomUUID(),
                input.userId(),
                input.purpose(),
                input.accepted(),
                input.textVersion(),
                now
        );
        consents.append(consent);
        events.publish(new ConsentChanged(
                UUID.randomUUID(),
                now,
                input.correlationId(),
                input.ipAddress(),
                consent.userId(),
                consent.purpose().name(),
                consent.accepted(),
                consent.textVersion(),
                consent.id()
        ));
        return new SetConsentOutput(new ConsentState(
                consent.purpose().name(),
                consent.accepted(),
                consent.textVersion(),
                consent.decidedAt()
        ));
    }
}
