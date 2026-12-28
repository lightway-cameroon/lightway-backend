package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public final class ZoneRefreshFailedException extends DomainException {

    public static final String CODE = "ZONE_REFRESH_FAILED";

    public ZoneRefreshFailedException(String message) {
        super(CODE, message);
    }
}