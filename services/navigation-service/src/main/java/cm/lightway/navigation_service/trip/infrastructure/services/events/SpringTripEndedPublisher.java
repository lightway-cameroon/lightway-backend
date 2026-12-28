package cm.lightway.navigation_service.trip.infrastructure.services.events;

import cm.lightway.navigation_service.trip.application.TripEndedPublisher;
import cm.lightway.navigation_service.trip.application.events.TripEnded;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class SpringTripEndedPublisher implements TripEndedPublisher {
    private final ApplicationEventPublisher events;

    public SpringTripEndedPublisher(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void publish(TripEnded event) {
        events.publishEvent(event);
    }
}
