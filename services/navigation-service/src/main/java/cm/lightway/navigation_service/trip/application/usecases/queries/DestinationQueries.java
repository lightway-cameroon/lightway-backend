package cm.lightway.navigation_service.trip.application.usecases.queries;

import cm.lightway.navigation_service.trip.domain.entities.SavedDestination;
import cm.lightway.navigation_service.trip.domain.repositories.SavedDestinationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class DestinationQueries {
    private final SavedDestinationRepository destinations;

    public DestinationQueries(SavedDestinationRepository destinations) {
        this.destinations = destinations;
    }

    @Transactional(readOnly = true)
    public List<SavedDestination> list(UUID userId) {
        return destinations.findByUserIdOrderByAddedAtDesc(userId);
    }
}
