package cm.lightway.auth.shared.application;

import cm.lightway.auth.shared.domain.DomainEvent;

public interface DomainEventPublisher {

    void publish(DomainEvent event);
}
