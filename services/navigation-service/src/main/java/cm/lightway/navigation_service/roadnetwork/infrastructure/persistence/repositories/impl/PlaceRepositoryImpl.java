package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.impl;

import cm.lightway.navigation_service.roadnetwork.domain.entities.Place;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.PlaceRepository;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.PlaceModel;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.PlaceJpaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class PlaceRepositoryImpl implements PlaceRepository {

    private final PlaceJpaRepository jpaRepository;

    public PlaceRepositoryImpl(PlaceJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Place save(Place place) {
        return jpaRepository.save(new PlaceModel(place)).toDomain();
    }

    @Override
    public Optional<Place> findByOsmKey(String osmType, long osmId) {
        return jpaRepository.findByOsmTypeAndOsmId(osmType, osmId).map(PlaceModel::toDomain);
    }

    @Override
    public List<Place> findValidByName(String text, Instant now, int limit) {
        return jpaRepository.findAllByExpiresAtAfterAndNameContainingIgnoreCaseOrderByNameAsc(
                        now, text, PageRequest.of(0, Math.max(1, limit)))
                .stream()
                .map(PlaceModel::toDomain)
                .toList();
    }
}