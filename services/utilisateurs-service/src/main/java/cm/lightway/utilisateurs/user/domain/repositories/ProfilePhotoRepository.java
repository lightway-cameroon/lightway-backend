package cm.lightway.utilisateurs.user.domain.repositories;

import cm.lightway.utilisateurs.user.domain.entities.ProfilePhoto;

import java.util.Optional;
import java.util.UUID;

public interface ProfilePhotoRepository {

    void save(ProfilePhoto photo);

    Optional<ProfilePhoto> findByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}
