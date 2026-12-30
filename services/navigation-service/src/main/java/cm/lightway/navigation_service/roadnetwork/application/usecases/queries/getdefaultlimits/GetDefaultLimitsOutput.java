package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.getdefaultlimits;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;

import java.util.List;

public record GetDefaultLimitsOutput(List<RoadDefaultLimit> limits) {

    public GetDefaultLimitsOutput {
        limits = List.copyOf(limits);
    }
}