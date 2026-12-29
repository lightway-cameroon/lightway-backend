package cm.lightway.navigation_service.scoring.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.scoring.domain.criterion.DrivingFact;
import cm.lightway.navigation_service.scoring.domain.entities.CriterionScore;
import cm.lightway.navigation_service.scoring.domain.entities.Evaluation;
import cm.lightway.navigation_service.scoring.domain.repositories.EvaluationRepository;
import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.CriterionScoreModel;
import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.EvaluationModel;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class EvaluationRepositoryImpl implements EvaluationRepository {

    private final EvaluationJpaRepository evaluations;
    private final CriterionScoreJpaRepository scores;

    public EvaluationRepositoryImpl(EvaluationJpaRepository evaluations, CriterionScoreJpaRepository scores) {
        this.evaluations = evaluations;
        this.scores = scores;
    }

    @Override
    public Evaluation save(Evaluation evaluation) {
        EvaluationModel model = new EvaluationModel();
        model.setId(evaluation.id());
        model.setTripId(evaluation.tripId());
        model.setRulesVersionId(evaluation.rulesVersionId());
        model.setStatus(evaluation.status());
        model.setGlobalScore(evaluation.globalScore());
        model.setCoverage(evaluation.coverage());
        model.setAttempts(evaluation.attempts());
        model.setReason(evaluation.reason());
        model.setEvaluatedAt(evaluation.evaluatedAt());
        evaluations.save(model);
        scores.deleteByEvaluationId(evaluation.id());
        for (CriterionScore score : evaluation.criterionScores()) {
            CriterionScoreModel scoreModel = new CriterionScoreModel();
            scoreModel.setId(score.id());
            scoreModel.setEvaluationId(evaluation.id());
            scoreModel.setCriterionCode(score.criterionCode());
            scoreModel.setSubScore(score.subScore());
            scoreModel.setEvaluated(score.evaluated());
            scoreModel.setCoverage(score.coverage());
            scoreModel.setMeasures(score.measures());
            scoreModel.setFacts(score.facts().stream().map(this::toFactModel).toList());
            scores.save(scoreModel);
        }
        return toDomain(model);
    }

    @Override
    public Optional<Evaluation> findByTripIdAndRulesVersionId(UUID tripId, UUID rulesVersionId) {
        return evaluations.findByTripIdAndRulesVersionId(tripId, rulesVersionId).map(this::toDomain);
    }

    private Evaluation toDomain(EvaluationModel model) {
        List<CriterionScore> criterionScores = scores.findByEvaluationId(model.getId()).stream()
                .map(score -> new CriterionScore(
                        score.getId(),
                        score.getCriterionCode(),
                        score.getSubScore(),
                        score.isEvaluated(),
                        score.getCoverage(),
                        score.getMeasures(),
                        score.getFacts() == null ? List.of() : score.getFacts().stream().map(this::toFact).toList()))
                .toList();
        return new Evaluation(
                model.getId(),
                model.getTripId(),
                model.getRulesVersionId(),
                model.getStatus(),
                model.getGlobalScore(),
                model.getCoverage(),
                model.getAttempts(),
                model.getReason(),
                model.getEvaluatedAt(),
                criterionScores);
    }

    private CriterionScoreModel.FactModel toFactModel(DrivingFact fact) {
        return new CriterionScoreModel.FactModel(
                fact.type(),
                fact.startedAt(),
                fact.endedAt(),
                fact.startSeq(),
                fact.endSeq(),
                fact.latitude(),
                fact.longitude(),
                fact.magnitude(),
                fact.details());
    }

    private DrivingFact toFact(CriterionScoreModel.FactModel fact) {
        return new DrivingFact(
                fact.type(),
                fact.startedAt(),
                fact.endedAt(),
                fact.startSeq(),
                fact.endSeq(),
                fact.latitude(),
                fact.longitude(),
                fact.magnitude(),
                fact.details());
    }
}
