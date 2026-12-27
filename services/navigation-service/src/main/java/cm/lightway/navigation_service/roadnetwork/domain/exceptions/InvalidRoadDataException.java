package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public final class InvalidRoadDataException extends DomainException {

    public InvalidRoadDataException(String message) {
        super("INVALID_ROAD_DATA", message);
    }
}