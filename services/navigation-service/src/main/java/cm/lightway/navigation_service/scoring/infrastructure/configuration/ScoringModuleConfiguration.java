package cm.lightway.navigation_service.scoring.infrastructure.configuration;

import cm.lightway.navigation_service.scoring.application.ScoreEngine;
import cm.lightway.navigation_service.scoring.application.usecases.commands.EvaluateTrip;
import cm.lightway.navigation_service.scoring.application.usecases.commands.activaterulesversion.ActivateRulesVersion;
import cm.lightway.navigation_service.scoring.application.usecases.commands.createrulesversion.CreateRulesVersion;
import cm.lightway.navigation_service.scoring.application.usecases.commands.requestrecompute.RequestRecompute;
import cm.lightway.navigation_service.scoring.application.usecases.queries.getrecomputejob.GetRecomputeJob;
import cm.lightway.navigation_service.scoring.application.usecases.queries.getrulesversion.GetRulesVersion;
import cm.lightway.navigation_service.scoring.application.usecases.queries.listrulesversions.ListRulesVersions;
import cm.lightway.navigation_service.scoring.domain.criterion.DrivingCriterion;
import cm.lightway.navigation_service.scoring.domain.criterion.SpeedCriterion;
import cm.lightway.navigation_service.scoring.domain.repositories.EvaluationRepository;
import cm.lightway.navigation_service.scoring.domain.repositories.RecomputeJobRepository;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionAudit;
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

    @Bean
    CreateRulesVersion createRulesVersion(
            RulesVersionRepository rulesVersions,
            RulesVersionAudit audit,
            List<DrivingCriterion> criteria,
            Clock clock
    ) {
        return new CreateRulesVersion(rulesVersions, audit, criteria, clock);
    }

    @Bean
    ActivateRulesVersion activateRulesVersion(
            RulesVersionRepository rulesVersions,
            RulesVersionAudit audit,
            Clock clock
    ) {
        return new ActivateRulesVersion(rulesVersions, audit, clock);
    }

    @Bean
    ListRulesVersions listRulesVersions(RulesVersionRepository rulesVersions) {
        return new ListRulesVersions(rulesVersions);
    }

    @Bean
    GetRulesVersion getRulesVersion(RulesVersionRepository rulesVersions) {
        return new GetRulesVersion(rulesVersions);
    }

    @Bean
    RequestRecompute requestRecompute(
            RulesVersionRepository rulesVersions,
            RecomputeJobRepository jobs,
            TripPositionsLookup trips,
            RulesVersionAudit audit,
            Clock clock
    ) {
        return new RequestRecompute(rulesVersions, jobs, trips, audit, clock);
    }

    @Bean
    GetRecomputeJob getRecomputeJob(RecomputeJobRepository jobs) {
        return new GetRecomputeJob(jobs);
    }
}
