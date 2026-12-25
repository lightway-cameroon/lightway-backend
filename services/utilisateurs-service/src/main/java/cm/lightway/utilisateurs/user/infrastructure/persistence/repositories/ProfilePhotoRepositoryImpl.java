package cm.lightway.utilisateurs.user.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.user.domain.entities.ProfilePhoto;
import cm.lightway.utilisateurs.user.domain.repositories.ProfilePhotoRepository;
import cm.lightway.utilisateurs.user.infrastructure.persistence.entities.ProfilePhotoPersistenceModel;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class ProfilePhotoRepositoryImpl implements ProfilePhotoRepository {

    private final ProfilePhotoJpaRepository jpa;

    public ProfilePhotoRepositoryImpl(ProfilePhotoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(ProfilePhoto photo) {
        ProfilePhotoPersistenceModel model = jpa.findById(photo.userId()).orElseGet(ProfilePhotoPersistenceModel::new);
        model.setUserId(photo.userId());
        model.setContent(photo.content());
        model.setContentType(photo.contentType());
        model.setUpdatedAt(photo.updatedAt());
        jpa.save(model);
    }

    @Override
    public Optional<ProfilePhoto> findByUserId(UUID userId) {
        return jpa.findById(userId).map(model -> ProfilePhoto.restore(
                model.getUserId(),
                model.getContentType(),
                model.getContent(),
                model.getUpdatedAt()
        ));
    }

    @Override
    public void deleteByUserId(UUID userId) {
        jpa.deleteById(userId);
    }
}
