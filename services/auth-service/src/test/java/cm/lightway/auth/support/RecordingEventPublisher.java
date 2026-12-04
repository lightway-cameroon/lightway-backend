package cm.lightway.auth.support;

import cm.lightway.auth.shared.application.DomainEventPublisher;
import cm.lightway.auth.shared.domain.DomainEvent;

import java.util.ArrayList;
import java.util.List;

public class RecordingEventPublisher implements DomainEventPublisher {

    private final List<DomainEvent> events = new ArrayList<>();

    @Override
    public void publish(DomainEvent event) {
        events.add(event);
    }

    public List<DomainEvent> events() {
        return List.copyOf(events);
    }
}
