package cm.lightway.auth.support;

import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryCredentialRepository implements CredentialRepository {

    private final Map<UUID, Credential> store = new LinkedHashMap<>();

    @Override
    public Credential save(Credential credential) {
        store.put(credential.userId(), credential);
        return credential;
    }

    @Override
    public Optional<Credential> findByUserId(UUID userId) {
        return Optional.ofNullable(store.get(userId));
    }

    @Override
    public Optional<Credential> findByEmail(String normalizedEmail) {
        return store.values().stream()
                .filter(credential -> credential.email().value().equals(normalizedEmail))
                .findFirst();
    }

    @Override
    public boolean existsByEmail(String normalizedEmail) {
        return findByEmail(normalizedEmail).isPresent();
    }

    @Override
    public boolean existsByRole(Role role) {
        return store.values().stream().anyMatch(credential -> credential.role() == role);
    }

    @Override
    public void deleteByUserId(UUID userId) {
        store.remove(userId);
    }
}
