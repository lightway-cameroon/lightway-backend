package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadZone;
import cm.lightway.navigation_service.roadnetwork.domain.entities.ZoneKey;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoadZoneRepository {

    RoadZone save(RoadZone zone);

    Optional<RoadZone> findById(UUID id);

    Optional<RoadZone> findByKey(ZoneKey key);

    List<RoadZone> findAll();
}