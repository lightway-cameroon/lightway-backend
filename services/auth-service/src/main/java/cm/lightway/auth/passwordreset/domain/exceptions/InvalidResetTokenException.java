package cm.lightway.auth.passwordreset.domain.exceptions;

import cm.lightway.auth.shared.domain.exception.DomainException;

public class InvalidResetTokenException extends DomainException {

    public InvalidResetTokenException() {
        super("INVALID_RESET_TOKEN", "Jeton de réinitialisation invalide ou expiré");
    }
}
