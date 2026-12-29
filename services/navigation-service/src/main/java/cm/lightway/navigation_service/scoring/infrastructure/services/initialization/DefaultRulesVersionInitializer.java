package cm.lightway.navigation_service.scoring.infrastructure.services.initialization;

import cm.lightway.navigation_service.scoring.domain.criterion.SpeedCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class DefaultRulesVersionInitializer implements ApplicationRunner {

    private final RulesVersionRepository rulesVersions;
    private final Clock clock;

    public DefaultRulesVersionInitializer(RulesVersionRepository rulesVersions, Clock clock) {
        this.rulesVersions = rulesVersions;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (rulesVersions.existsAny()) {
            return;
        }
        Instant now = clock.instant();
        rulesVersions.save(new RulesVersion(
                UUID.randomUUID(),
                1,
                RulesVersionStatus.ACTIVE,
                now,
                now,
                List.of(new RuleCriterion(
                        SpeedCriterion.CODE,
                        true,
                        1,
                        Map.of(
                                "toleranceKmh", 5,
                                "minimumDurationSeconds", 5,
                                "maximumAccuracyM", 30,
                                "minimumSpeedKmh", 5,
                                "minimumReliability", Reliability.MOYENNE.name(),
                                "minimumCoverage", 0.50
                        )
                ))
        ));
    }
}
