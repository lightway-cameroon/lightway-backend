package cm.lightway.auth.account.application.usecases.commands.register;

import cm.lightway.auth.account.application.gateways.UserDirectory;
import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.events.CredentialCreated;
import cm.lightway.auth.account.domain.exceptions.EmailAlreadyUsedException;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.account.domain.valueobjects.PasswordHash;
import cm.lightway.auth.shared.application.DomainEventPublisher;
import cm.lightway.auth.shared.application.IssuedTokens;
import cm.lightway.auth.shared.application.PasswordHasher;
import cm.lightway.auth.shared.application.TokenIssuer;
import cm.lightway.auth.shared.domain.exception.DomainValidationException;
import cm.lightway.auth.shared.domain.services.PasswordPolicy;
import cm.lightway.auth.shared.domain.valueobjects.Email;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public class Register {

    private final CredentialRepository credentials;
    private final UserDirectory userDirectory;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;
    private final DomainEventPublisher events;
    private final Clock clock;

    public Register(
            CredentialRepository credentials,
            UserDirectory userDirectory,
            PasswordHasher passwordHasher,
            TokenIssuer tokenIssuer,
            DomainEventPublisher events,
            Clock clock
    ) {
        this.credentials = credentials;
        this.userDirectory = userDirectory;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
        this.events = events;
        this.clock = clock;
    }

    public RegisterOutput execute(RegisterInput input) {
        Email email = Email.of(input.email());
        if (input.name() == null || input.name().isBlank()) {
            throw new DomainValidationException("Le nom est obligatoire");
        }
        PasswordPolicy.validate(input.password());
        if (credentials.existsByEmail(email.value())) {
            throw new EmailAlreadyUsedException();
        }

        Role role = input.role() == null ? Role.CONDUCTEUR : input.role();
        String encodedPassword = passwordHasher.hash(input.password());

        UserDirectory.CreatedUser created = userDirectory.createUser(
                email.value(),
                input.name().trim(),
                input.phone() == null ? null : input.phone().trim(),
                role,
                input.correlationId(),
                input.ipAddress()
        );

        Instant now = clock.instant();
        Credential credential = Credential.create(
                created.userId(),
                email,
                PasswordHash.of(encodedPassword),
                created.role() == null ? role : created.role(),
                now
        );

        try {
            credentials.save(credential);
        } catch (RuntimeException failure) {
            compensate(created.userId(), input.correlationId());
            throw failure;
        }

        events.publish(new CredentialCreated(
                UUID.randomUUID(),
                now,
                input.correlationId(),
                input.ipAddress(),
                credential.userId(),
                credential.role().name()
        ));

        IssuedTokens tokens = tokenIssuer.issueFor(credential.userId(), credential.role().name());
        return new RegisterOutput(credential.userId(), tokens);
    }

    private void compensate(UUID userId, String correlationId) {
        try {
            userDirectory.deleteUser(userId, correlationId);
        } catch (RuntimeException ignored) {
            // La tâche de rapprochement périodique gère les échecs de compensation (§18).
        }
    }
}
