package cm.lightway.navigation_service.trip.application;

import cm.lightway.navigation_service.trip.application.events.TripEnded;

public interface TripEndedPublisher {
    void publish(TripEnded event);
}
