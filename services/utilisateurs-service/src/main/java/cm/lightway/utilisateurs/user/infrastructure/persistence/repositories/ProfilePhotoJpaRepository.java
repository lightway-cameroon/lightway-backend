package cm.lightway.utilisateurs.user.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.user.infrastructure.persistence.entities.ProfilePhotoPersistenceModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProfilePhotoJpaRepository extends JpaRepository<ProfilePhotoPersistenceModel, UUID> {
}
