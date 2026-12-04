package cm.lightway.auth.account.domain.exceptions;

import cm.lightway.auth.shared.domain.exception.DomainException;

public class EmailAlreadyUsedException extends DomainException {

    public EmailAlreadyUsedException() {
        super("EMAIL_ALREADY_USED", "Cette adresse e-mail est déjà utilisée");
    }
}
