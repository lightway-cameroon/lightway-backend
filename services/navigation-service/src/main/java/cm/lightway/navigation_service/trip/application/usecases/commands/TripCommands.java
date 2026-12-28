package cm.lightway.navigation_service.trip.application.usecases.commands;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.domain.exception.DomainValidationException;
import cm.lightway.navigation_service.shared.domain.exception.InvalidPointException;
import cm.lightway.navigation_service.trip.application.TripEndedPublisher;
import cm.lightway.navigation_service.trip.application.events.TripEnded;
import cm.lightway.navigation_service.trip.domain.entities.Trip;
import cm.lightway.navigation_service.trip.domain.entities.TripPoint;
import cm.lightway.navigation_service.trip.domain.enums.TripStatus;
import cm.lightway.navigation_service.trip.domain.exceptions.TripNotActiveException;
import cm.lightway.navigation_service.trip.domain.exceptions.TripNotFoundException;
import cm.lightway.navigation_service.trip.domain.exceptions.TripPointsBatchTooLargeException;
import cm.lightway.navigation_service.trip.domain.repositories.TripPointRepository;
import cm.lightway.navigation_service.trip.domain.repositories.TripRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TripCommands {
    public static final int MAX_POINTS_PER_BATCH = 200;

    private final TripRepository trips;
    private final TripPointRepository points;
    private final TripEndedPublisher events;

    public TripCommands(TripRepository trips, TripPointRepository points,
                        TripEndedPublisher events) {
        this.trips = trips;
        this.points = points;
        this.events = events;
    }

    @Transactional
    public Trip create(UUID userId, UUID clientTripId, Instant startedAt) {
        UUID effectiveClientId = clientTripId == null ? UUID.randomUUID() : clientTripId;
        Instant effectiveStartedAt = startedAt == null ? Instant.now() : startedAt;
        var existing = trips.findByClientTripIdAndUserId(effectiveClientId, userId);
        if (existing.isPresent()) {
            return existing.get();
        }
        return trips.save(new Trip(UUID.randomUUID(), effectiveClientId, userId, effectiveStartedAt));
    }

    @Transactional
    public PointBatchResult append(UUID userId, UUID tripId, List<PointInput> inputPoints) {
        if (inputPoints.size() > MAX_POINTS_PER_BATCH) {
            throw new TripPointsBatchTooLargeException(inputPoints.size(), MAX_POINTS_PER_BATCH);
        }
        Trip trip = requireOwnedActive(userId, tripId);
        int accepted = 0;
        int duplicates = 0;
        int rejected = 0;

        for (PointInput input : inputPoints) {
            if (input.seq() <= 0 || input.recordedAt() == null) {
                rejected++;
                continue;
            }
            if (points.existsByTripIdAndSeq(tripId, input.seq())) {
                duplicates++;
                continue;
            }
            try {
                GeoPoint geo = new GeoPoint(input.latitude(), input.longitude(), input.headingDeg());
                if ((input.accuracyM() != null && input.accuracyM() < 0)
                        || (input.speedKmh() != null && input.speedKmh() < 0)) {
                    rejected++;
                    continue;
                }
                points.save(new TripPoint(UUID.randomUUID(), tripId, input.seq(), input.recordedAt(),
                        geo.latitude(), geo.longitude(), input.speedKmh(), input.accuracyM(),
                        geo.headingDeg(), input.extras()));
                trip.markPointReceived(input.recordedAt());
                accepted++;
            } catch (InvalidPointException exception) {
                rejected++;
            }
        }
        trips.save(trip);
        return new PointBatchResult(accepted, duplicates, rejected);
    }

    @Transactional
    public Trip end(UUID userId, UUID tripId, Instant endedAt) {
        Trip trip = requireOwned(userId, tripId);
        if (trip.getStatus() != TripStatus.EN_COURS) {
            throw new TripNotActiveException();
        }
        Instant effectiveEnd = endedAt == null ? Instant.now() : endedAt;
        if (effectiveEnd.isBefore(trip.getStartedAt())) {
            throw new DomainValidationException("La fin du trajet précède son début");
        }
        trip.end(effectiveEnd);
        Trip saved = trips.save(trip);
        events.publish(new TripEnded(saved.getId(), saved.getUserId(), saved.getEndedAt()));
        return saved;
    }

    @Transactional
    public Trip cancel(UUID userId, UUID tripId) {
        Trip trip = requireOwned(userId, tripId);
        if (trip.getStatus() != TripStatus.EN_COURS) {
            throw new TripNotActiveException();
        }
        trip.cancel();
        return trips.save(trip);
    }

    private Trip requireOwnedActive(UUID userId, UUID tripId) {
        Trip trip = requireOwned(userId, tripId);
        if (trip.getStatus() != TripStatus.EN_COURS) {
            throw new TripNotActiveException();
        }
        return trip;
    }

    private Trip requireOwned(UUID userId, UUID tripId) {
        return trips.findByIdAndUserId(tripId, userId)
                .orElseThrow(TripNotFoundException::new);
    }

    public record PointInput(int seq, Instant recordedAt, double latitude, double longitude,
                             Double speedKmh, Double accuracyM, Double headingDeg,
                             Map<String, Double> extras) {
    }

    public record PointBatchResult(int accepted, int duplicates, int rejected) {
    }
}
