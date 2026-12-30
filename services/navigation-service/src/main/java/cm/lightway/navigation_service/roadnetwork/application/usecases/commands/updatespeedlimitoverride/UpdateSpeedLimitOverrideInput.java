package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatespeedlimitoverride;

import java.util.UUID;

public record UpdateSpeedLimitOverrideInput(UUID id, Integer limitKmh, String reason, UUID authorId) {
}