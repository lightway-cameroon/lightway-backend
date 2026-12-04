package cm.lightway.auth.account.domain.exceptions;

import cm.lightway.auth.shared.domain.exception.DomainException;

public class UserDirectoryUnavailableException extends DomainException {

    public UserDirectoryUnavailableException(String message) {
        super("SERVICE_UNAVAILABLE", message);
    }
}
