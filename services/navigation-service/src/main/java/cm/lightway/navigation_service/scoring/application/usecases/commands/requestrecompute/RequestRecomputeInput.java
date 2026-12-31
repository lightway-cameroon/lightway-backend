package cm.lightway.navigation_service.scoring.application.usecases.commands.requestrecompute;

import java.util.List;
import java.util.UUID;

public record RequestRecomputeInput(UUID rulesVersionId, List<UUID> tripIds, UUID authorId) {
    public RequestRecomputeInput {
        tripIds = tripIds == null ? List.of() : List.copyOf(tripIds);
    }
}
