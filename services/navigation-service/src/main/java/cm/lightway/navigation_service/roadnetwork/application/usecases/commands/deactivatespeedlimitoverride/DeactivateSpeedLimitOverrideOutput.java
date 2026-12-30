package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.deactivatespeedlimitoverride;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;

public record DeactivateSpeedLimitOverrideOutput(RoadSpeedOverride override) {
}