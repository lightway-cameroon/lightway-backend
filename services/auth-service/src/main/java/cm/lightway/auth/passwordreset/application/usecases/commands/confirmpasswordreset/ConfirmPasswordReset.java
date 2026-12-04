package cm.lightway.auth.passwordreset.application.usecases.commands.confirmpasswordreset;

import cm.lightway.auth.passwordreset.domain.entities.PasswordResetToken;
import cm.lightway.auth.passwordreset.domain.events.PasswordChanged;
import cm.lightway.auth.passwordreset.domain.exceptions.InvalidResetTokenException;
import cm.lightway.auth.passwordreset.domain.repositories.PasswordResetTokenRepository;
import cm.lightway.auth.shared.application.CredentialAccess;
import cm.lightway.auth.shared.application.CredentialAccess.CredentialView;
import cm.lightway.auth.shared.application.DomainEventPublisher;
import cm.lightway.auth.shared.application.PasswordHasher;
import cm.lightway.auth.shared.application.SessionRevoker;
import cm.lightway.auth.shared.domain.exception.AccountSuspendedException;
import cm.lightway.auth.shared.domain.security.Sha256;
import cm.lightway.auth.shared.domain.services.PasswordPolicy;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public class ConfirmPasswordReset {

    private final PasswordResetTokenRepository resetTokens;
    private final CredentialAccess credentials;
    private final PasswordHasher passwordHasher;
    private final SessionRevoker sessionRevoker;
    private final DomainEventPublisher events;
    private final Clock clock;

    public ConfirmPasswordReset(
            PasswordResetTokenRepository resetTokens,
            CredentialAccess credentials,
            PasswordHasher passwordHasher,
            SessionRevoker sessionRevoker,
            DomainEventPublisher events,
            Clock clock
    ) {
        this.resetTokens = resetTokens;
        this.credentials = credentials;
        this.passwordHasher = passwordHasher;
        this.sessionRevoker = sessionRevoker;
        this.events = events;
        this.clock = clock;
    }

    public void execute(ConfirmPasswordResetInput input) {
        PasswordPolicy.validate(input.newPassword());
        if (input.token() == null || input.token().isBlank()) {
            throw new InvalidResetTokenException();
        }

        Instant now = clock.instant();
        PasswordResetToken token = resetTokens.findByTokenHash(Sha256.hash(input.token().trim()))
                .orElseThrow(InvalidResetTokenException::new);

        if (token.isUsed() || token.isExpiredAt(now)) {
            throw new InvalidResetTokenException();
        }

        CredentialView credential = credentials.findByUserId(token.userId()).orElse(null);
        if (credential == null || !credential.isActive()) {
            throw new AccountSuspendedException();
        }

        String encodedPassword = passwordHasher.hash(input.newPassword());
        credentials.updatePasswordHash(credential.userId(), encodedPassword, now);

        token.markUsed(now);
        resetTokens.save(token);
        resetTokens.markAllPendingUsedForUser(credential.userId(), now);
        sessionRevoker.revokeAllForUser(credential.userId(), now);

        events.publish(new PasswordChanged(
                UUID.randomUUID(),
                now,
                input.correlationId(),
                input.ipAddress(),
                credential.userId(),
                Sha256.hash(credential.email())
        ));
    }
}
