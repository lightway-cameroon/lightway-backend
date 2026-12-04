package cm.lightway.auth.passwordreset.infrastructure.configuration;

import cm.lightway.auth.passwordreset.application.gateways.EmailSender;
import cm.lightway.auth.passwordreset.application.usecases.commands.confirmpasswordreset.ConfirmPasswordReset;
import cm.lightway.auth.passwordreset.application.usecases.commands.requestpasswordreset.RequestPasswordReset;
import cm.lightway.auth.passwordreset.domain.repositories.PasswordResetTokenRepository;
import cm.lightway.auth.shared.application.CredentialAccess;
import cm.lightway.auth.shared.application.DomainEventPublisher;
import cm.lightway.auth.shared.application.OpaqueTokenGenerator;
import cm.lightway.auth.shared.application.PasswordHasher;
import cm.lightway.auth.shared.application.SessionRevoker;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class PasswordResetModuleConfiguration {

    @Bean
    RequestPasswordReset requestPasswordReset(
            CredentialAccess credentials,
            PasswordResetTokenRepository resetTokens,
            OpaqueTokenGenerator tokenGenerator,
            EmailSender emailSender,
            DomainEventPublisher events,
            Clock clock
    ) {
        return new RequestPasswordReset(credentials, resetTokens, tokenGenerator, emailSender, events, clock);
    }

    @Bean
    ConfirmPasswordReset confirmPasswordReset(
            PasswordResetTokenRepository resetTokens,
            CredentialAccess credentials,
            PasswordHasher passwordHasher,
            SessionRevoker sessionRevoker,
            DomainEventPublisher events,
            Clock clock
    ) {
        return new ConfirmPasswordReset(resetTokens, credentials, passwordHasher, sessionRevoker, events, clock);
    }
}
