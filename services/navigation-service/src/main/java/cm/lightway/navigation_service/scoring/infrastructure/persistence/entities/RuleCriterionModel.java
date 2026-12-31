package cm.lightway.navigation_service.scoring.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "scoring_rule_criterion", uniqueConstraints = @UniqueConstraint(
        name = "uk_scoring_rule_criterion", columnNames = {"rules_version_id", "criterion_code"}))
public class RuleCriterionModel {
    @Id
    @Column(name = "rule_criterion_id")
    private UUID id;
    @Column(name = "rules_version_id", nullable = false)
    private UUID rulesVersionId;
    @Column(name = "criterion_code", nullable = false)
    private String criterionCode;
    @Column(nullable = false)
    private boolean enabled;
    @Column(nullable = false)
    private double weight;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, Object> parameters;

    public RuleCriterionModel() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getRulesVersionId() { return rulesVersionId; }
    public void setRulesVersionId(UUID rulesVersionId) { this.rulesVersionId = rulesVersionId; }
    public String getCriterionCode() { return criterionCode; }
    public void setCriterionCode(String criterionCode) { this.criterionCode = criterionCode; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public Map<String, Object> getParameters() { return parameters; }
    public void setParameters(Map<String, Object> parameters) { this.parameters = parameters; }
}
