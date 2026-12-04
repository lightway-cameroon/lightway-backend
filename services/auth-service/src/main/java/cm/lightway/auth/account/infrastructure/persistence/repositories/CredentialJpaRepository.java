package cm.lightway.auth.account.infrastructure.persistence.repositories;

import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.infrastructure.persistence.entities.CredentialPersistenceModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CredentialJpaRepository extends JpaRepository<CredentialPersistenceModel, UUID> {

    Optional<CredentialPersistenceModel> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);
}
