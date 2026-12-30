package cm.lightway.navigation_service.roadnetwork.domain.entities;

import java.util.List;

public record SpeedLimitImportParseResult(
        List<SpeedLimitImportEntry> entries,
        List<SpeedLimitImportIssue> errors) {

    public SpeedLimitImportParseResult {
        entries = List.copyOf(entries);
        errors = List.copyOf(errors);
    }
}