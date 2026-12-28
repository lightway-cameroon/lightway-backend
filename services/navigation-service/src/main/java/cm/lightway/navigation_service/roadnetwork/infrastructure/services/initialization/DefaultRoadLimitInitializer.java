package cm.lightway.navigation_service.roadnetwork.infrastructure.services.initialization;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class DefaultRoadLimitInitializer implements ApplicationRunner {

    private static final UUID SYSTEM_USER_ID = new UUID(0L, 0L);
    private static final Map<RoadType, Integer> INITIAL_LIMITS = Map.of(
            RoadType.AUTOROUTE, 110,
            RoadType.ROUTE_NATIONALE, 90,
            RoadType.PRIMAIRE, 90,
            RoadType.SECONDAIRE, 70,
            RoadType.TERTIAIRE, 60,
            RoadType.NON_CLASSEE, 50,
            RoadType.RESIDENTIELLE, 50,
            RoadType.ZONE_DE_RENCONTRE, 20);

    private final DefaultLimitRepository repository;

    public DefaultRoadLimitInitializer(DefaultLimitRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }

        Instant initializedAt = Instant.now();
        INITIAL_LIMITS.forEach((roadType, limitKmh) -> repository.save(
                new RoadDefaultLimit(roadType, limitKmh, SYSTEM_USER_ID, initializedAt)));
    }
}
