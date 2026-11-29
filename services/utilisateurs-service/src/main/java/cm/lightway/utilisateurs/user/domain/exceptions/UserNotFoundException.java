package cm.lightway.utilisateurs.user.domain.exceptions;

import cm.lightway.utilisateurs.shared.domain.exception.DomainException;

import java.util.UUID;

public class UserNotFoundException extends DomainException {

    public static final String CODE = "USER_NOT_FOUND";

    public UserNotFoundException(UUID userId) {
        super(CODE, "Utilisateur introuvable");
    }
}
