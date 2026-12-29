package cm.lightway.navigation_service.scoring.infrastructure.persistence;

import cm.lightway.navigation_service.scoring.domain.criterion.DrivingFact;
import cm.lightway.navigation_service.scoring.domain.entities.CriterionScore;
import cm.lightway.navigation_service.scoring.domain.entities.Evaluation;
import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.EvaluationStatus;
import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.domain.repositories.EvaluationRepository;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ScoringPersistenceTest {

    @Autowired
    private RulesVersionRepository rulesVersions;
    @Autowired
    private EvaluationRepository evaluations;

    @Test
    void persistenceAdaptersMapScoringObjects() {
        UUID versionId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-28T09:00:00Z");
        rulesVersions.save(new RulesVersion(
                versionId,
                99,
                RulesVersionStatus.BROUILLON,
                now,
                null,
                List.of(new RuleCriterion("SPEED", true, 1, Map.of("toleranceKmh", 5)))
        ));

        RulesVersion storedVersion = rulesVersions.findById(versionId).orElseThrow();
        assertEquals(99, storedVersion.versionNumber());
        assertEquals("SPEED", storedVersion.criteria().get(0).criterionCode());

        UUID tripId = UUID.randomUUID();
        UUID evaluationId = UUID.randomUUID();
        evaluations.save(new Evaluation(
                evaluationId,
                tripId,
                versionId,
                EvaluationStatus.CALCULE,
                92.5,
                1,
                1,
                null,
                now,
                List.of(new CriterionScore(
                        UUID.randomUUID(),
                        "SPEED",
                        92.5,
                        true,
                        1,
                        Map.of("speedingCount", 1.0),
                        List.of(new DrivingFact(
                                "SPEEDING",
                                now,
                                now.plusSeconds(15),
                                50,
                                65,
                                3.848,
                                11.507,
                                18,
                                Map.of("durationSeconds", 15.0)
                        ))
                ))
        ));

        Evaluation stored = evaluations.findByTripIdAndRulesVersionId(tripId, versionId).orElseThrow();
        assertEquals(EvaluationStatus.CALCULE, stored.status());
        assertEquals(92.5, stored.globalScore());
        assertEquals(1, stored.criterionScores().get(0).facts().size());
        assertTrue(rulesVersions.findActive().isPresent());
    }
}
