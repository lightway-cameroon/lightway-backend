package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.impl;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadSegmentModel;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.RoadSegmentJpaRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RoadSegmentRepositoryImpl implements RoadSegmentRepository {

    private final RoadSegmentJpaRepository jpaRepository;

    public RoadSegmentRepositoryImpl(RoadSegmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RoadSegment save(RoadSegment segment) {
        return jpaRepository.save(new RoadSegmentModel(segment)).toDomain();
    }

    @Override
    public List<RoadSegment> saveAll(List<RoadSegment> segments) {
        List<RoadSegmentModel> models = segments.stream().map(RoadSegmentModel::new).toList();
        return jpaRepository.saveAll(models).stream().map(RoadSegmentModel::toDomain).toList();
    }

    @Override
    public Optional<RoadSegment> findById(UUID id) {
        return jpaRepository.findById(id).map(RoadSegmentModel::toDomain);
    }

    @Override
    public List<RoadSegment> findByZoneId(UUID zoneId) {
        return jpaRepository.findAllByZoneId(zoneId).stream().map(RoadSegmentModel::toDomain).toList();
    }

    @Override
    @Transactional
    public void deleteByZoneId(UUID zoneId) {
        jpaRepository.deleteByZoneId(zoneId);
    }

    @Override
    public Optional<RoadSegment> findNearestWithin25Meters(GeoPoint point) {
        return jpaRepository.findNearbyWithin25Meters(
                        point.latitude(), point.longitude(), point.headingDeg(), 1).stream()
                .findFirst()
                .flatMap(match -> jpaRepository.findById(match.getId()))
                .map(RoadSegmentModel::toDomain);
    }
}
