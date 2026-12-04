package cm.lightway.auth.session.domain.exceptions;

import cm.lightway.auth.shared.domain.exception.DomainException;

public class InvalidRefreshTokenException extends DomainException {

    public InvalidRefreshTokenException() {
        super("INVALID_REFRESH_TOKEN", "Jeton de renouvellement invalide ou expiré");
    }
}
