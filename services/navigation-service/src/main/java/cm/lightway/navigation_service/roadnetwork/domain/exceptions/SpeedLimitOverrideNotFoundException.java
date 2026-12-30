package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

import java.util.UUID;

public final class SpeedLimitOverrideNotFoundException extends DomainException {

    public SpeedLimitOverrideNotFoundException(UUID id) {
        super("SPEED_LIMIT_OVERRIDE_NOT_FOUND", "La limite administrateur " + id + " est introuvable");
    }
}