package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments;

import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;

public record SearchSegmentsInput(
        Double latitude,
        Double longitude,
        String name,
        RoadType roadType,
        int page,
        int size) {
}