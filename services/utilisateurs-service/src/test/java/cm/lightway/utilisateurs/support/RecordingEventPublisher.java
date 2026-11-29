package cm.lightway.utilisateurs.support;

import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;
import cm.lightway.utilisateurs.shared.domain.DomainEvent;

import java.util.ArrayList;
import java.util.List;

public final class RecordingEventPublisher implements DomainEventPublisher {

    private final List<DomainEvent> events = new ArrayList<>();

    @Override
    public void publish(DomainEvent event) {
        events.add(event);
    }

    public List<DomainEvent> events() {
        return List.copyOf(events);
    }
}
