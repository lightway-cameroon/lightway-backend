package cm.lightway.navigation_service.roadnetwork.infrastructure.configuration;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoadNetworkModuleConfiguration {

    @Bean
    LookupSpeedLimits lookupSpeedLimits(SpeedLimitResolver resolver) {
        return new LookupSpeedLimits(resolver);
    }
}
