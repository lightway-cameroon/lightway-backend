package cm.lightway.utilisateurs.user.domain.exceptions;

import cm.lightway.utilisateurs.shared.domain.exception.DomainException;

public class ProfilePhotoNotFoundException extends DomainException {

    public static final String CODE = "PHOTO_NOT_FOUND";

    public ProfilePhotoNotFoundException() {
        super(CODE, "Photo de profil introuvable");
    }
}
