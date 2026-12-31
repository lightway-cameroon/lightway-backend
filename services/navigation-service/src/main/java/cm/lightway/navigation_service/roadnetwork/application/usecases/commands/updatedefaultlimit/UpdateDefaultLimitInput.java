package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatedefaultlimit;

import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;

import java.util.UUID;

public record UpdateDefaultLimitInput(RoadType roadType, Integer limitKmh, UUID authorId) {
}