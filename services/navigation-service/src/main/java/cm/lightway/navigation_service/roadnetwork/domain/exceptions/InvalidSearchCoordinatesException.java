package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public final class InvalidSearchCoordinatesException extends DomainException {

    public static final String CODE = "INVALID_SEARCH_COORDINATES";

    public InvalidSearchCoordinatesException(String message) {
        super(CODE, message);
    }
}