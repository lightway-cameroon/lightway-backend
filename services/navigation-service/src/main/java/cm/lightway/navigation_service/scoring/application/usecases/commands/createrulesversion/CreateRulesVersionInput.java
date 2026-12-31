package cm.lightway.navigation_service.scoring.application.usecases.commands.createrulesversion;

import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;

import java.util.List;
import java.util.UUID;

public record CreateRulesVersionInput(List<RuleCriterion> criteria, UUID authorId) {
    public CreateRulesVersionInput {
        criteria = criteria == null ? List.of() : List.copyOf(criteria);
    }
}
