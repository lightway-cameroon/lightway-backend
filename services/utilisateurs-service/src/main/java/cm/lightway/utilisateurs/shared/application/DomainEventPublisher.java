package cm.lightway.utilisateurs.shared.application;

import cm.lightway.utilisateurs.shared.domain.DomainEvent;

public interface DomainEventPublisher {

    void publish(DomainEvent event);
}
