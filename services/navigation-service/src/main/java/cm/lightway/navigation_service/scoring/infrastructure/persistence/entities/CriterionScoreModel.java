package cm.lightway.navigation_service.scoring.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "scoring_criterion_score")
public class CriterionScoreModel {
    @Id
    @Column(name = "criterion_score_id")
    private UUID id;
    @Column(name = "evaluation_id", nullable = false)
    private UUID evaluationId;
    @Column(name = "criterion_code", nullable = false)
    private String criterionCode;
    @Column(name = "sub_score", nullable = false)
    private double subScore;
    @Column(nullable = false)
    private boolean evaluated;
    @Column(nullable = false)
    private double coverage;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, Double> measures;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private List<FactModel> facts;

    public CriterionScoreModel() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getEvaluationId() { return evaluationId; }
    public void setEvaluationId(UUID evaluationId) { this.evaluationId = evaluationId; }
    public String getCriterionCode() { return criterionCode; }
    public void setCriterionCode(String criterionCode) { this.criterionCode = criterionCode; }
    public double getSubScore() { return subScore; }
    public void setSubScore(double subScore) { this.subScore = subScore; }
    public boolean isEvaluated() { return evaluated; }
    public void setEvaluated(boolean evaluated) { this.evaluated = evaluated; }
    public double getCoverage() { return coverage; }
    public void setCoverage(double coverage) { this.coverage = coverage; }
    public Map<String, Double> getMeasures() { return measures; }
    public void setMeasures(Map<String, Double> measures) { this.measures = measures; }
    public List<FactModel> getFacts() { return facts; }
    public void setFacts(List<FactModel> facts) { this.facts = facts; }

    public record FactModel(
            String type,
            Instant startedAt,
            Instant endedAt,
            int startSeq,
            int endSeq,
            double latitude,
            double longitude,
            double magnitude,
            Map<String, Object> details
    ) {
    }
}
