package cm.lightway.auth.account.infrastructure.persistence.repositories;

import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.account.infrastructure.persistence.mappers.CredentialPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class CredentialRepositoryImpl implements CredentialRepository {

    private final CredentialJpaRepository jpa;

    public CredentialRepositoryImpl(CredentialJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Credential save(Credential credential) {
        return CredentialPersistenceMapper.toDomain(
                jpa.save(CredentialPersistenceMapper.toModel(credential))
        );
    }

    @Override
    public Optional<Credential> findByUserId(UUID userId) {
        return jpa.findById(userId).map(CredentialPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Credential> findByEmail(String normalizedEmail) {
        return jpa.findByEmail(normalizedEmail).map(CredentialPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String normalizedEmail) {
        return jpa.existsByEmail(normalizedEmail);
    }

    @Override
    public boolean existsByRole(Role role) {
        return jpa.existsByRole(role);
    }

    @Override
    public void deleteByUserId(UUID userId) {
        jpa.deleteById(userId);
    }
}
