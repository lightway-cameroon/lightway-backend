package cm.lightway.navigation_service.scoring.application.usecases.commands.activaterulesversion;

import java.util.UUID;

public record ActivateRulesVersionInput(UUID rulesVersionId, UUID authorId) {
}
