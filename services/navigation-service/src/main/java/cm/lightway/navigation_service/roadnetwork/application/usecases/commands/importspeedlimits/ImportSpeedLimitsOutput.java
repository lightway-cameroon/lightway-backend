package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.importspeedlimits;

import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportIssue;

import java.util.List;

public record ImportSpeedLimitsOutput(int imported, int rejected, List<SpeedLimitImportIssue> errors) {

    public ImportSpeedLimitsOutput {
        errors = List.copyOf(errors);
    }
}