package cm.lightway.navigation_service.scoring.infrastructure.configuration;

import cm.lightway.navigation_service.scoring.application.ScoreEngine;
import cm.lightway.navigation_service.scoring.application.usecases.commands.EvaluateTrip;
import cm.lightway.navigation_service.scoring.domain.criterion.DrivingCriterion;
import cm.lightway.navigation_service.scoring.domain.criterion.SpeedCriterion;
import cm.lightway.navigation_service.scoring.domain.repositories.EvaluationRepository;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;
import cm.lightway.navigation_service.scoring.infrastructure.services.TransactionalScoreEngine;
import cm.lightway.navigation_service.shared.application.SpeedLimitLookup;
import cm.lightway.navigation_service.shared.application.TripPositionsLookup;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.util.List;

@Configuration
@EnableAsync
public class ScoringModuleConfiguration {

    @Bean
    DrivingCriterion speedCriterion() {
        return new SpeedCriterion();
    }

    @Bean
    ScoreEngine scoreEngine(
            TripPositionsLookup trips,
            SpeedLimitLookup speedLimits,
            RulesVersionRepository rulesVersions,
            EvaluationRepository evaluations,
            List<DrivingCriterion> criteria,
            Clock clock,
            PlatformTransactionManager transactionManager
    ) {
        EvaluateTrip evaluateTrip = new EvaluateTrip(
                trips, speedLimits, rulesVersions, evaluations, criteria, clock);
        return new TransactionalScoreEngine(evaluateTrip, new TransactionTemplate(transactionManager));
    }
}
