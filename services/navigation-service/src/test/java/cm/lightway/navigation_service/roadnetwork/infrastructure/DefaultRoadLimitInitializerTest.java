package cm.lightway.navigation_service.roadnetwork.infrastructure;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitRepository;
import cm.lightway.navigation_service.roadnetwork.infrastructure.services.DefaultRoadLimitInitializer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DefaultRoadLimitInitializerTest {

    @Test
    void insertsInitialLimitsWhenRepositoryIsEmpty() throws Exception {
        InMemoryDefaultLimitRepository repository = new InMemoryDefaultLimitRepository();
        DefaultRoadLimitInitializer initializer = new DefaultRoadLimitInitializer(repository);

        initializer.run(null);

        assertEquals(8, repository.findAll().size());
        Map.of(
                RoadType.AUTOROUTE, 110,
                RoadType.ROUTE_NATIONALE, 90,
                RoadType.PRIMAIRE, 90,
                RoadType.SECONDAIRE, 70,
                RoadType.TERTIAIRE, 60,
                RoadType.NON_CLASSEE, 50,
                RoadType.RESIDENTIELLE, 50,
                RoadType.ZONE_DE_RENCONTRE, 20)
                .forEach((roadType, limitKmh) -> assertEquals(
                        limitKmh, repository.findByRoadType(roadType).orElseThrow().limitKmh()));
    }

    @Test
    void doesNotChangeExistingDefaultLimits() throws Exception {
        InMemoryDefaultLimitRepository repository = new InMemoryDefaultLimitRepository();
        RoadDefaultLimit existingLimit = new RoadDefaultLimit(RoadType.AUTOROUTE, 100, null, null);
        repository.save(existingLimit);
        DefaultRoadLimitInitializer initializer = new DefaultRoadLimitInitializer(repository);

        initializer.run(null);

        assertEquals(List.of(existingLimit), repository.findAll());
    }

    private static final class InMemoryDefaultLimitRepository implements DefaultLimitRepository {

        private final List<RoadDefaultLimit> limits = new ArrayList<>();

        @Override
        public RoadDefaultLimit save(RoadDefaultLimit limit) {
            limits.removeIf(existing -> existing.roadType() == limit.roadType());
            limits.add(limit);
            return limit;
        }

        @Override
        public Optional<RoadDefaultLimit> findByRoadType(RoadType roadType) {
            return limits.stream().filter(limit -> limit.roadType() == roadType).findFirst();
        }

        @Override
        public List<RoadDefaultLimit> findAll() {
            return List.copyOf(limits);
        }
    }
}