package cm.lightway.auth.account.application.usecases.commands.createstaffcredential;

import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.exceptions.EmailAlreadyUsedException;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.account.domain.valueobjects.PasswordHash;
import cm.lightway.auth.shared.application.PasswordHasher;
import cm.lightway.auth.shared.domain.exception.DomainValidationException;
import cm.lightway.auth.shared.domain.services.PasswordPolicy;
import cm.lightway.auth.shared.domain.valueobjects.Email;

import java.time.Clock;

public final class CreateStaffCredential {

    private final CredentialRepository credentials;
    private final PasswordHasher passwordHasher;
    private final Clock clock;

    public CreateStaffCredential(CredentialRepository credentials, PasswordHasher passwordHasher, Clock clock) {
        this.credentials = credentials;
        this.passwordHasher = passwordHasher;
        this.clock = clock;
    }

    public void execute(CreateStaffCredentialInput input) {
        if (input.role() != Role.ADMINISTRATEUR) {
            throw new DomainValidationException("Ce point d'accès ne crée que des comptes administrateur");
        }
        if (input.userId() == null) {
            throw new DomainValidationException("L'identifiant utilisateur est obligatoire");
        }
        PasswordPolicy.validate(input.password());
        Email email = Email.of(input.email());
        if (credentials.existsByEmail(email.value()) || credentials.findByUserId(input.userId()).isPresent()) {
            throw new EmailAlreadyUsedException();
        }
        credentials.save(Credential.create(
                input.userId(),
                email,
                PasswordHash.of(passwordHasher.hash(input.password())),
                Role.ADMINISTRATEUR,
                clock.instant()
        ));
    }
}
