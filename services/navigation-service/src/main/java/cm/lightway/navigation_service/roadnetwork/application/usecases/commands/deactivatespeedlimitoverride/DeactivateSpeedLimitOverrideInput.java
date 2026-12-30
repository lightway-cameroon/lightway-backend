package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.deactivatespeedlimitoverride;

import java.util.UUID;

public record DeactivateSpeedLimitOverrideInput(UUID id, UUID authorId) {
}