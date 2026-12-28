package cm.lightway.navigation_service.roadnetwork.infrastructure.configuration;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.EnsureZoneLoaded;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.ZoneLoading;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadDataSource;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadZoneRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitResolver;
import cm.lightway.navigation_service.roadnetwork.infrastructure.services.zone.TransactionalZoneLoading;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Duration;

@Configuration
public class RoadNetworkModuleConfiguration {

    @Bean
    Clock roadNetworkClock() {
        return Clock.systemUTC();
    }

    @Bean
    LookupSpeedLimits lookupSpeedLimits(SpeedLimitResolver resolver) {
        return new LookupSpeedLimits(resolver);
    }

    @Bean
    ZoneLoading zoneLoading(
            RoadZoneRepository zoneRepository,
            RoadSegmentRepository segmentRepository,
            RoadDataSource roadDataSource,
            Clock clock,
            PlatformTransactionManager transactionManager,
            @Value("${navigation.zone.validity-days:30}") long validityDays) {
        EnsureZoneLoaded ensureZoneLoaded = new EnsureZoneLoaded(
                zoneRepository, segmentRepository, roadDataSource, clock, Duration.ofDays(validityDays));
        return new TransactionalZoneLoading(ensureZoneLoaded, new TransactionTemplate(transactionManager));
    }
}
