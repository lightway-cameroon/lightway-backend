package cm.lightway.auth.passwordreset.application.usecases.commands.requestpasswordreset;

import cm.lightway.auth.passwordreset.application.gateways.EmailSender;
import cm.lightway.auth.passwordreset.domain.entities.PasswordResetToken;
import cm.lightway.auth.passwordreset.domain.events.PasswordResetRequested;
import cm.lightway.auth.passwordreset.domain.repositories.PasswordResetTokenRepository;
import cm.lightway.auth.shared.application.CredentialAccess;
import cm.lightway.auth.shared.application.CredentialAccess.CredentialView;
import cm.lightway.auth.shared.application.DomainEventPublisher;
import cm.lightway.auth.shared.application.OpaqueTokenGenerator;
import cm.lightway.auth.shared.domain.security.Sha256;
import cm.lightway.auth.shared.domain.valueobjects.Email;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class RequestPasswordReset {

    public static final Duration RESET_TOKEN_TTL = Duration.ofMinutes(30);

    private final CredentialAccess credentials;
    private final PasswordResetTokenRepository resetTokens;
    private final OpaqueTokenGenerator tokenGenerator;
    private final EmailSender emailSender;
    private final DomainEventPublisher events;
    private final Clock clock;

    public RequestPasswordReset(
            CredentialAccess credentials,
            PasswordResetTokenRepository resetTokens,
            OpaqueTokenGenerator tokenGenerator,
            EmailSender emailSender,
            DomainEventPublisher events,
            Clock clock
    ) {
        this.credentials = credentials;
        this.resetTokens = resetTokens;
        this.tokenGenerator = tokenGenerator;
        this.emailSender = emailSender;
        this.events = events;
        this.clock = clock;
    }

    public void execute(RequestPasswordResetInput input) {
        Email email = Email.of(input.email());
        CredentialView credential = credentials.findByEmail(email.value()).orElse(null);
        if (credential == null || !credential.isActive()) {
            return;
        }

        Instant now = clock.instant();
        Instant expiresAt = now.plus(RESET_TOKEN_TTL);
        resetTokens.markAllPendingUsedForUser(credential.userId(), now);

        String rawToken = tokenGenerator.generate();
        PasswordResetToken resetToken = PasswordResetToken.create(
                credential.userId(),
                Sha256.hash(rawToken),
                expiresAt,
                now
        );
        resetTokens.save(resetToken);
        emailSender.sendPasswordReset(credential.email(), rawToken, expiresAt);

        events.publish(new PasswordResetRequested(
                UUID.randomUUID(),
                now,
                input.correlationId(),
                input.ipAddress(),
                credential.userId(),
                Sha256.hash(credential.email())
        ));
    }
}
