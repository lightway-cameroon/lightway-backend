package cm.lightway.navigation_service.trip.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.trip.domain.entities.Trip;
import cm.lightway.navigation_service.trip.domain.enums.TripStatus;
import cm.lightway.navigation_service.trip.domain.repositories.TripRepository;
import cm.lightway.navigation_service.trip.infrastructure.persistence.entities.TripModel;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TripRepositoryImpl implements TripRepository {
    private final TripJpaRepository jpa;

    public TripRepositoryImpl(TripJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Trip save(Trip trip) {
        return toDomain(jpa.save(toModel(trip)));
    }

    @Override
    public Optional<Trip> findById(UUID id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Trip> findByIdAndUserId(UUID id, UUID userId) {
        return jpa.findByIdAndUserId(id, userId).map(this::toDomain);
    }

    @Override
    public Optional<Trip> findByClientTripIdAndUserId(UUID clientTripId, UUID userId) {
        return jpa.findByClientTripIdAndUserId(clientTripId, userId).map(this::toDomain);
    }

    @Override
    public List<Trip> findByUserIdOrderByStartedAtDesc(UUID userId) {
        return jpa.findByUserIdOrderByStartedAtDesc(userId).stream()
                .map(this::toDomain).toList();
    }

    @Override
    public TripSearchPage searchForAdministration(UUID userId, TripStatus status, int page, int size) {
        var result = jpa.searchForAdministration(userId, status, PageRequest.of(
                page, size));
        return new TripSearchPage(result.getContent().stream().map(this::toDomain).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(),
                result.getTotalPages());
    }

    private TripModel toModel(Trip trip) {
        TripModel model = new TripModel();
        model.setId(trip.getId());
        model.setClientTripId(trip.getClientTripId());
        model.setUserId(trip.getUserId());
        model.setStatus(trip.getStatus());
        model.setStartedAt(trip.getStartedAt());
        model.setEndedAt(trip.getEndedAt());
        model.setLastPointReceivedAt(trip.getLastPointReceivedAt());
        model.setPointCount(trip.getPointCount());
        model.setDistanceM(trip.getDistanceM());
        model.setDurationS(trip.getDurationS());
        return model;
    }

    private Trip toDomain(TripModel model) {
        return Trip.restore(model.getId(), model.getClientTripId(), model.getUserId(),
                model.getStatus(), model.getStartedAt(), model.getEndedAt(),
                model.getLastPointReceivedAt(), model.getPointCount(), model.getDistanceM(),
                model.getDurationS());
    }
}
