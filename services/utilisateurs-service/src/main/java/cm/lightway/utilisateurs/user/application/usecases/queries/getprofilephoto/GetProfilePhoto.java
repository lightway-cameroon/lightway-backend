package cm.lightway.utilisateurs.user.application.usecases.queries.getprofilephoto;

import cm.lightway.utilisateurs.user.application.ActiveAdministrator;
import cm.lightway.utilisateurs.user.domain.entities.ProfilePhoto;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;
import cm.lightway.utilisateurs.user.domain.exceptions.ForbiddenOperationException;
import cm.lightway.utilisateurs.user.domain.exceptions.ProfilePhotoNotFoundException;
import cm.lightway.utilisateurs.user.domain.exceptions.UserNotFoundException;
import cm.lightway.utilisateurs.user.domain.repositories.ProfilePhotoRepository;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

public final class GetProfilePhoto {

    private final UserRepository users;
    private final ProfilePhotoRepository photos;

    public GetProfilePhoto(UserRepository users, ProfilePhotoRepository photos) {
        this.users = users;
        this.photos = photos;
    }

    public GetProfilePhotoOutput execute(GetProfilePhotoInput input) {
        User target = users.findById(input.userId()).orElseThrow(() -> new UserNotFoundException(input.userId()));
        if (!target.id().equals(input.requesterId())) {
            ActiveAdministrator.require(users, input.requesterId());
        } else if (target.status() == AccountStatus.SUPPRIME) {
            throw new ForbiddenOperationException("Ce compte est supprimé");
        }
        if (target.status() == AccountStatus.SUPPRIME) {
            throw new ProfilePhotoNotFoundException();
        }
        ProfilePhoto photo = photos.findByUserId(target.id()).orElseThrow(ProfilePhotoNotFoundException::new);
        return new GetProfilePhotoOutput(photo.contentType(), photo.content());
    }
}
