package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.impl;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegmentMatch;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegmentSearchPage;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentSearchRepository;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadSegmentModel;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.NearbyRoadSegmentProjection;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.RoadSegmentJpaRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class RoadSegmentSearchRepositoryImpl implements RoadSegmentSearchRepository {

    private final RoadSegmentJpaRepository jpaRepository;

    public RoadSegmentSearchRepositoryImpl(RoadSegmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<RoadSegmentMatch> findNearestWithin25Meters(GeoPoint point, int limit) {
        List<NearbyRoadSegmentProjection> matches = jpaRepository.findNearbyWithin25Meters(
                point.latitude(), point.longitude(), null, limit);
        List<RoadSegmentMatch> results = new ArrayList<>(matches.size());
        for (NearbyRoadSegmentProjection match : matches) {
            jpaRepository.findById(match.getId())
                    .map(RoadSegmentModel::toDomain)
                    .ifPresent(segment -> results.add(new RoadSegmentMatch(segment, match.getDistanceM())));
        }
        return List.copyOf(results);
    }

    @Override
    public RoadSegmentSearchPage searchByName(String normalizedName, RoadType roadType, int page, int size) {
        Page<RoadSegmentModel> result = jpaRepository.searchByName(
                normalizedName, roadType == null ? null : roadType.name(), PageRequest.of(page, size));
        return new RoadSegmentSearchPage(
                result.getContent().stream().map(RoadSegmentModel::toDomain).toList(), result.getTotalElements());
    }
}