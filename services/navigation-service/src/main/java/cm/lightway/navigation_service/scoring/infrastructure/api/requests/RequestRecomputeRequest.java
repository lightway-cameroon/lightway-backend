package cm.lightway.navigation_service.scoring.infrastructure.api.requests;

import java.util.List;
import java.util.UUID;

public record RequestRecomputeRequest(List<UUID> tripIds) {
}
