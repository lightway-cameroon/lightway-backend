package cm.lightway.navigation_service.trip.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.trip.domain.entities.TripPoint;
import cm.lightway.navigation_service.trip.domain.repositories.TripPointRepository;
import cm.lightway.navigation_service.trip.infrastructure.persistence.entities.TripPointModel;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public class TripPointRepositoryImpl implements TripPointRepository {
    private final TripPointJpaRepository jpa;
    private final TripJpaRepository trips;

    public TripPointRepositoryImpl(TripPointJpaRepository jpa, TripJpaRepository trips) {
        this.jpa = jpa;
        this.trips = trips;
    }

    @Override
    public TripPoint save(TripPoint point) {
        TripPointModel model = new TripPointModel();
        model.setId(point.id());
        model.setTrip(trips.getReferenceById(point.tripId()));
        model.setSeq(point.seq());
        model.setRecordedAt(point.recordedAt());
        model.setLatitude(point.latitude());
        model.setLongitude(point.longitude());
        model.setSpeedKmh(point.speedKmh());
        model.setAccuracyM(point.accuracyM());
        model.setHeadingDeg(point.headingDeg());
        model.setExtras(point.extras());
        return toDomain(jpa.save(model));
    }

    @Override
    public boolean existsByTripIdAndSeq(UUID tripId, int seq) {
        return jpa.existsByTrip_IdAndSeq(tripId, seq);
    }

    @Override
    public List<TripPoint> findByTripIdOrderBySeqAsc(UUID tripId, int page, int size) {
        return jpa.findByTrip_IdOrderBySeqAsc(tripId, PageRequest.of(page, size))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public long deleteByRecordedAtBefore(Instant cutoff) {
        return jpa.deleteByRecordedAtBefore(cutoff);
    }

    private TripPoint toDomain(TripPointModel model) {
        return new TripPoint(model.getId(), model.getTrip().getId(), model.getSeq(),
                model.getRecordedAt(), model.getLatitude(), model.getLongitude(),
                model.getSpeedKmh(), model.getAccuracyM(), model.getHeadingDeg(),
                model.getExtras());
    }
}
