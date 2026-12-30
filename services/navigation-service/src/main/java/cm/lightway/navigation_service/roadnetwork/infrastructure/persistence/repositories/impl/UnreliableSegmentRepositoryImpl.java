package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.impl;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.UnreliableSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadSegmentModel;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.RoadSegmentJpaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UnreliableSegmentRepositoryImpl implements UnreliableSegmentRepository {

    private final RoadSegmentJpaRepository jpaRepository;

    public UnreliableSegmentRepositoryImpl(RoadSegmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<RoadSegment> findWithoutReliableLimit(RoadType roadType, int page, int size) {
        return jpaRepository.findWithoutReliableLimit(roadType, PageRequest.of(page, size)).stream()
                .map(RoadSegmentModel::toDomain)
                .toList();
    }

    @Override
    public long countWithoutReliableLimit(RoadType roadType) {
        return jpaRepository.countWithoutReliableLimit(roadType);
    }
}