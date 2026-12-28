package cm.lightway.navigation_service.trip.application.usecases.commands;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.domain.exception.DomainValidationException;
import cm.lightway.navigation_service.trip.domain.entities.SavedDestination;
import cm.lightway.navigation_service.trip.domain.exceptions.DestinationLimitException;
import cm.lightway.navigation_service.trip.domain.exceptions.DestinationNotFoundException;
import cm.lightway.navigation_service.trip.domain.repositories.SavedDestinationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DestinationCommands {
    public static final int MAX_DESTINATIONS_PER_USER = 50;
    private final SavedDestinationRepository destinations;

    public DestinationCommands(SavedDestinationRepository destinations) {
        this.destinations = destinations;
    }

    @Transactional
    public SavedDestination save(UUID userId, String label, String name, String address,
                                 String placeType, double latitude, double longitude) {
        GeoPoint point = new GeoPoint(latitude, longitude, null);
        if (label == null || label.isBlank()) {
            throw new DomainValidationException("Le libellé de la destination est obligatoire");
        }
        if (destinations.countByUserId(userId) >= MAX_DESTINATIONS_PER_USER) {
            throw new DestinationLimitException();
        }
        return destinations.save(new SavedDestination(UUID.randomUUID(), userId, label.trim(), name,
                address, placeType, point.latitude(), point.longitude()));
    }

    @Transactional
    public void delete(UUID userId, UUID destinationId) {
        SavedDestination destination = destinations.findByIdAndUserId(destinationId, userId)
                .orElseThrow(DestinationNotFoundException::new);
        destinations.delete(destination);
    }
}
