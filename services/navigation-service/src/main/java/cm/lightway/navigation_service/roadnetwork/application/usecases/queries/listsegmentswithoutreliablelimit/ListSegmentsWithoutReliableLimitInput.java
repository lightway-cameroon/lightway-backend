package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit;

import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;

public record ListSegmentsWithoutReliableLimitInput(RoadType roadType, int page, int size) {
}