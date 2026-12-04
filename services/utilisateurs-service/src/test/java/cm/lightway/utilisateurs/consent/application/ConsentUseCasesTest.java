package cm.lightway.utilisateurs.consent.application;

import cm.lightway.utilisateurs.consent.application.usecases.commands.setconsent.SetConsent;
import cm.lightway.utilisateurs.consent.application.usecases.commands.setconsent.SetConsentInput;
import cm.lightway.utilisateurs.consent.application.usecases.queries.listmyconsents.ListMyConsents;
import cm.lightway.utilisateurs.consent.application.usecases.queries.listmyconsents.ListMyConsentsInput;
import cm.lightway.utilisateurs.consent.domain.entities.Consent;
import cm.lightway.utilisateurs.consent.domain.entities.ConsentSubject;
import cm.lightway.utilisateurs.consent.domain.enums.ConsentPurpose;
import cm.lightway.utilisateurs.consent.domain.exceptions.ConsentForbiddenException;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentRepository;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentSubjectRepository;
import cm.lightway.utilisateurs.support.RecordingEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsentUseCasesTest {

    private final UUID userId = UUID.randomUUID();
    private final Clock clock = Clock.fixed(Instant.parse("2026-11-21T10:00:00Z"), ZoneOffset.UTC);
    private InMemoryConsents consents;
    private InMemorySubjects subjects;
    private RecordingEventPublisher events;
    private SetConsent setConsent;
    private ListMyConsents listMyConsents;

    @BeforeEach
    void setUp() {
        consents = new InMemoryConsents();
        subjects = new InMemorySubjects();
        events = new RecordingEventPublisher();
        subjects.save(new ConsentSubject(userId, "CONDUCTEUR", "ACTIF"));
        setConsent = new SetConsent(subjects, consents, events, clock);
        listMyConsents = new ListMyConsents(subjects, consents);
    }

    @Test
    void keepsHistoryAndExposesTheLatestDecisionPerPurpose() {
        setConsent.execute(new SetConsentInput(
                userId, ConsentPurpose.LOCALISATION_ARRIERE_PLAN, true, "2026-1", "c1", "10.0.0.2"));
        Clock later = Clock.fixed(Instant.parse("2026-11-22T10:00:00Z"), ZoneOffset.UTC);
        new SetConsent(subjects, consents, events, later).execute(new SetConsentInput(
                userId, ConsentPurpose.LOCALISATION_ARRIERE_PLAN, false, "2026-2", "c2", "10.0.0.2"));

        assertEquals(2, consents.findByUserId(userId).size());
        var states = listMyConsents.execute(new ListMyConsentsInput(userId)).consents();
        assertEquals(3, states.size());
        var location = states.stream()
                .filter(state -> state.purpose().equals("LOCALISATION_ARRIERE_PLAN"))
                .findFirst()
                .orElseThrow();
        assertEquals(Boolean.FALSE, location.accepted());
        assertEquals("2026-2", location.textVersion());
        var statistics = states.stream()
                .filter(state -> state.purpose().equals("STATISTIQUES_ANONYMES"))
                .findFirst()
                .orElseThrow();
        assertNull(statistics.accepted());
        assertTrue(events.events().stream().anyMatch(event -> "consent.changed".equals(event.type())));
    }

    @Test
    void refusesConsentWhenTheDriverIsSuspended() {
        subjects.save(new ConsentSubject(userId, "CONDUCTEUR", "SUSPENDU"));
        assertThrows(ConsentForbiddenException.class, () -> setConsent.execute(new SetConsentInput(
                userId, ConsentPurpose.STATISTIQUES_ANONYMES, true, "2026-1", null, null)));
    }

    private static final class InMemoryConsents implements ConsentRepository {
        private final List<Consent> stored = new ArrayList<>();

        @Override
        public void append(Consent consent) {
            stored.add(consent);
        }

        @Override
        public List<Consent> findByUserId(UUID userId) {
            return stored.stream().filter(consent -> consent.userId().equals(userId)).toList();
        }
    }

    private static final class InMemorySubjects implements ConsentSubjectRepository {
        private final Map<UUID, ConsentSubject> stored = new HashMap<>();

        @Override
        public Optional<ConsentSubject> findByUserId(UUID userId) {
            return Optional.ofNullable(stored.get(userId));
        }

        @Override
        public void save(ConsentSubject subject) {
            stored.put(subject.userId(), subject);
        }
    }
}
