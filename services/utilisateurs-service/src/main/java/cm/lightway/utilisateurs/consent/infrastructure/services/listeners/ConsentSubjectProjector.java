package cm.lightway.utilisateurs.consent.infrastructure.services.listeners;

import cm.lightway.utilisateurs.consent.domain.entities.ConsentSubject;
import cm.lightway.utilisateurs.consent.domain.repositories.ConsentSubjectRepository;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserCreated;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserDeleted;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserReactivated;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserSuspended;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ConsentSubjectProjector {

    private final ConsentSubjectRepository subjects;

    public ConsentSubjectProjector(ConsentSubjectRepository subjects) {
        this.subjects = subjects;
    }

    @EventListener
    public void onUserCreated(UserCreated event) {
        subjects.save(new ConsentSubject(event.userId(), event.role(), event.status()));
    }

    @EventListener
    public void onUserSuspended(UserSuspended event) {
        updateStatus(event.userId(), event.newStatus());
    }

    @EventListener
    public void onUserReactivated(UserReactivated event) {
        updateStatus(event.userId(), event.newStatus());
    }

    @EventListener
    public void onUserDeleted(UserDeleted event) {
        updateStatus(event.userId(), "SUPPRIME");
    }

    private void updateStatus(java.util.UUID userId, String status) {
        ConsentSubject subject = subjects.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Projection de consentement absente pour " + userId));
        subject.changeStatus(status);
        subjects.save(subject);
    }
}
