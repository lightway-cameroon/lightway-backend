package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.createspeedlimitoverride;

import java.util.UUID;

public record CreateSpeedLimitOverrideInput(UUID segmentId, Integer limitKmh, String reason, UUID authorId) {
}