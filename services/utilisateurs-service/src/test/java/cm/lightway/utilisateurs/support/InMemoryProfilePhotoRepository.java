package cm.lightway.utilisateurs.support;

import cm.lightway.utilisateurs.user.domain.entities.ProfilePhoto;
import cm.lightway.utilisateurs.user.domain.repositories.ProfilePhotoRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class InMemoryProfilePhotoRepository implements ProfilePhotoRepository {

    private final Map<UUID, ProfilePhoto> photos = new HashMap<>();

    @Override
    public void save(ProfilePhoto photo) {
        photos.put(photo.userId(), photo);
    }

    @Override
    public Optional<ProfilePhoto> findByUserId(UUID userId) {
        return Optional.ofNullable(photos.get(userId));
    }

    @Override
    public void deleteByUserId(UUID userId) {
        photos.remove(userId);
    }
}
