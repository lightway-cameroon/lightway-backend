package cm.lightway.auth.session.application.usecases.commands.login;

import cm.lightway.auth.session.domain.events.LoginFailed;
import cm.lightway.auth.session.domain.events.LoginSucceeded;
import cm.lightway.auth.shared.application.CredentialAccess;
import cm.lightway.auth.shared.application.CredentialAccess.CredentialView;
import cm.lightway.auth.shared.application.DomainEventPublisher;
import cm.lightway.auth.shared.application.IssuedTokens;
import cm.lightway.auth.shared.application.PasswordHasher;
import cm.lightway.auth.shared.application.TokenIssuer;
import cm.lightway.auth.shared.domain.exception.AccountLockedException;
import cm.lightway.auth.shared.domain.exception.AccountSuspendedException;
import cm.lightway.auth.shared.domain.exception.InvalidCredentialsException;
import cm.lightway.auth.shared.domain.security.Sha256;
import cm.lightway.auth.shared.domain.valueobjects.Email;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class Login {

    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    private final CredentialAccess credentials;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;
    private final DomainEventPublisher events;
    private final Clock clock;

    public Login(
            CredentialAccess credentials,
            PasswordHasher passwordHasher,
            TokenIssuer tokenIssuer,
            DomainEventPublisher events,
            Clock clock
    ) {
        this.credentials = credentials;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
        this.events = events;
        this.clock = clock;
    }

    public LoginOutput execute(LoginInput input) {
        Email email = Email.of(input.email());
        Instant now = clock.instant();
        String emailHash = Sha256.hash(email.value());

        CredentialView credential = credentials.findByEmail(email.value()).orElse(null);
        if (credential == null || credential.isDeleted()) {
            publishFailure(now, input, emailHash);
            throw new InvalidCredentialsException();
        }
        if (credential.isSuspended()) {
            publishFailure(now, input, emailHash);
            throw new AccountSuspendedException();
        }
        if (credential.isLockedAt(now)) {
            publishFailure(now, input, emailHash);
            throw new AccountLockedException();
        }
        if (input.password() == null || !passwordHasher.matches(input.password(), credential.passwordHash())) {
            int nextFailures = credential.failedAttempts() + 1;
            Instant lockUntil = nextFailures >= MAX_FAILED_ATTEMPTS ? now.plus(LOCK_DURATION) : null;
            credentials.recordFailedAttempt(credential.userId(), nextFailures, lockUntil, now);
            publishFailure(now, input, emailHash);
            if (lockUntil != null) {
                throw new AccountLockedException();
            }
            throw new InvalidCredentialsException();
        }

        if (credential.failedAttempts() > 0 || credential.lockedUntil() != null) {
            credentials.resetFailedAttempts(credential.userId(), now);
        }

        IssuedTokens tokens = tokenIssuer.issueFor(credential.userId(), credential.role());
        events.publish(new LoginSucceeded(
                UUID.randomUUID(),
                now,
                input.correlationId(),
                input.ipAddress(),
                credential.userId(),
                credential.role()
        ));
        return new LoginOutput(tokens);
    }

    private void publishFailure(Instant now, LoginInput input, String emailHash) {
        events.publish(new LoginFailed(
                UUID.randomUUID(),
                now,
                input.correlationId(),
                input.ipAddress(),
                emailHash
        ));
    }
}
