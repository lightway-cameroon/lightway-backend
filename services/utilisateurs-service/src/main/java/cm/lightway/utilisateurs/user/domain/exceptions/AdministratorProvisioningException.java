package cm.lightway.utilisateurs.user.domain.exceptions;

import cm.lightway.utilisateurs.shared.domain.exception.DomainException;

public class AdministratorProvisioningException extends DomainException {

    public static final String CODE = "ACCOUNT_PROVISIONING_FAILED";

    public AdministratorProvisioningException() {
        super(CODE, "Le compte administrateur n'a pas pu être activé");
    }
}
