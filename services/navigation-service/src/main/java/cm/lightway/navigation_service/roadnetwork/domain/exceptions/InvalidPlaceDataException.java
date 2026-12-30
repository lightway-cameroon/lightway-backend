package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public final class InvalidPlaceDataException extends DomainException {

    public static final String CODE = "INVALID_PLACE_DATA";

    public InvalidPlaceDataException(String message) {
        super(CODE, message);
    }
}