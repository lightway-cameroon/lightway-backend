package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public final class InvalidSearchTextException extends DomainException {

    public static final String CODE = "INVALID_SEARCH_TEXT";

    public InvalidSearchTextException(String message) {
        super(CODE, message);
    }
}