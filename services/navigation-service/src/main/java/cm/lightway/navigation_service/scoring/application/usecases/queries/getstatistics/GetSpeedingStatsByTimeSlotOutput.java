package cm.lightway.navigation_service.scoring.application.usecases.queries.getstatistics;

import cm.lightway.navigation_service.scoring.domain.entities.SpeedingStatsByTimeSlot;

import java.util.List;

public record GetSpeedingStatsByTimeSlotOutput(
        List<SpeedingStatsByTimeSlot> timeSlots
) {
}
