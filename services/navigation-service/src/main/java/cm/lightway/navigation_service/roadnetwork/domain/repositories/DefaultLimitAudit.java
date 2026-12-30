package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;

import java.util.UUID;

public interface DefaultLimitAudit {

    void record(RoadType roadType, int limitKmh, UUID authorId);
}