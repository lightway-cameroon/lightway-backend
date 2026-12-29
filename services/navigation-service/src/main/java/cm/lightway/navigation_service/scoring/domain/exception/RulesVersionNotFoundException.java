package cm.lightway.navigation_service.scoring.domain.exception;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public class RulesVersionNotFoundException extends DomainException {

    public RulesVersionNotFoundException() {
        super("RULES_VERSION_NOT_FOUND", "Version de règles introuvable");
    }
}
