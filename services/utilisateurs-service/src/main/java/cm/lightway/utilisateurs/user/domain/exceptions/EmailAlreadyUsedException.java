package cm.lightway.utilisateurs.user.domain.exceptions;

import cm.lightway.utilisateurs.shared.domain.exception.DomainException;

public class EmailAlreadyUsedException extends DomainException {

    public static final String CODE = "EMAIL_ALREADY_USED";

    public EmailAlreadyUsedException() {
        super(CODE, "Cet e-mail est déjà utilisé");
    }
}
