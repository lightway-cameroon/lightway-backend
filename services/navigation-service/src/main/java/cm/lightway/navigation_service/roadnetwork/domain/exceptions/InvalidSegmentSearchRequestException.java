package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public final class InvalidSegmentSearchRequestException extends DomainException {

    public static final String CODE = "INVALID_REQUEST";

    public InvalidSegmentSearchRequestException(String message) {
        super(CODE, message);
    }
}