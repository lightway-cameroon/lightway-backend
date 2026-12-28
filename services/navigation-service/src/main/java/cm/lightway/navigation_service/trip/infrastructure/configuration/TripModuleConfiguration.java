package cm.lightway.navigation_service.trip.infrastructure.configuration;

import cm.lightway.navigation_service.trip.application.TripEndedPublisher;
import cm.lightway.navigation_service.trip.application.usecases.commands.DestinationCommands;
import cm.lightway.navigation_service.trip.application.usecases.commands.TripCommands;
import cm.lightway.navigation_service.trip.application.usecases.queries.DestinationQueries;
import cm.lightway.navigation_service.trip.application.usecases.queries.TripQueries;
import cm.lightway.navigation_service.trip.domain.repositories.SavedDestinationRepository;
import cm.lightway.navigation_service.trip.domain.repositories.TripPointRepository;
import cm.lightway.navigation_service.trip.domain.repositories.TripRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TripModuleConfiguration {
    @Bean
    TripCommands tripCommands(TripRepository trips, TripPointRepository points,
                              TripEndedPublisher events) {
        return new TripCommands(trips, points, events);
    }

    @Bean
    DestinationCommands destinationCommands(SavedDestinationRepository destinations) {
        return new DestinationCommands(destinations);
    }

    @Bean
    TripQueries tripQueries(TripRepository trips, TripPointRepository points) {
        return new TripQueries(trips, points);
    }

    @Bean
    DestinationQueries destinationQueries(SavedDestinationRepository destinations) {
        return new DestinationQueries(destinations);
    }
}
