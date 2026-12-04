package cm.lightway.utilisateurs.user.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.user.infrastructure.persistence.entities.UserPersistenceModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface UserJpaRepository extends JpaRepository<UserPersistenceModel, UUID>, JpaSpecificationExecutor<UserPersistenceModel> {

    Optional<UserPersistenceModel> findByEmail(String email);
}
