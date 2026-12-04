package cm.lightway.auth.account.domain.repositories;

import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.Role;

import java.util.Optional;
import java.util.UUID;

public interface CredentialRepository {

    Credential save(Credential credential);

    Optional<Credential> findByUserId(UUID userId);

    Optional<Credential> findByEmail(String normalizedEmail);

    boolean existsByEmail(String normalizedEmail);

    boolean existsByRole(Role role);

    void deleteByUserId(UUID userId);
}
