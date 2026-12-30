package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.importspeedlimits;

import cm.lightway.navigation_service.roadnetwork.domain.enums.SpeedLimitImportFormat;

import java.util.UUID;

public record ImportSpeedLimitsInput(String content, SpeedLimitImportFormat format, UUID authorId) {
}