package cm.lightway.navigation_service.scoring.domain.exception;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public class InvalidRulesVersionException extends DomainException {

    public InvalidRulesVersionException(String message) {
        super("INVALID_RULES_VERSION", message);
    }
}
