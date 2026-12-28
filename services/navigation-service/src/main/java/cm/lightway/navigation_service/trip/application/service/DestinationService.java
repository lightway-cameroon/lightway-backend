package cm.lightway.navigation_service.trip.application.service;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.domain.exception.DomainException;
import cm.lightway.navigation_service.shared.domain.exception.DomainValidationException;
import cm.lightway.navigation_service.trip.domain.entities.SavedDestination;
import cm.lightway.navigation_service.trip.domain.repositories.SavedDestinationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DestinationService {
    public static final int MAX_DESTINATIONS_PER_USER = 50;
    private final SavedDestinationRepository destinations;

    public DestinationService(SavedDestinationRepository destinations) {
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

    @Transactional(readOnly = true)
    public List<SavedDestination> list(UUID userId) {
        return destinations.findByUserIdOrderByAddedAtDesc(userId);
    }

    @Transactional
    public void delete(UUID userId, UUID destinationId) {
        SavedDestination destination = destinations.findByIdAndUserId(destinationId, userId)
                .orElseThrow(DestinationNotFoundException::new);
        destinations.delete(destination);
    }

    public static class DestinationNotFoundException extends DomainException {
        public DestinationNotFoundException() {
            super("DESTINATION_NOT_FOUND", "Destination introuvable");
        }
    }

    public static class DestinationLimitException extends DomainException {
        public DestinationLimitException() {
            super("DESTINATION_LIMIT_REACHED", "Le plafond de 50 destinations est atteint");
        }
    }
}
