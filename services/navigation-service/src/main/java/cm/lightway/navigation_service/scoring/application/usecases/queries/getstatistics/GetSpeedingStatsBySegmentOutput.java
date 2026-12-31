package cm.lightway.navigation_service.scoring.application.usecases.queries.getstatistics;

import cm.lightway.navigation_service.scoring.domain.entities.SpeedingStatsBySegment;

import java.util.List;

public record GetSpeedingStatsBySegmentOutput(
        List<SpeedingStatsBySegment> segments
) {
}
