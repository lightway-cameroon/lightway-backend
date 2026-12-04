package cm.lightway.auth.session.domain.exceptions;

import cm.lightway.auth.shared.domain.exception.DomainException;

public class RefreshTokenReuseException extends DomainException {

    public RefreshTokenReuseException() {
        super("REFRESH_TOKEN_REUSE", "Réutilisation d'un jeton de renouvellement détectée ; session révoquée");
    }
}
