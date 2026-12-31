package cm.lightway.navigation_service.scoring.application.usecases.commands.requestrecompute;

import cm.lightway.navigation_service.scoring.domain.entities.RecomputeJob;

public record RequestRecomputeOutput(RecomputeJob job) {
}
