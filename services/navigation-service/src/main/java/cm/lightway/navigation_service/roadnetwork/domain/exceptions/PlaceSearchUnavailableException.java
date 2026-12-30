package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public final class PlaceSearchUnavailableException extends DomainException {

    public static final String CODE = "SOURCE_INDISPONIBLE";

    public PlaceSearchUnavailableException(String message) {
        super(CODE, message);
    }
}