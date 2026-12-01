package cm.lightway.auth.session.infrastructure.configuration;

import cm.lightway.auth.session.application.gateways.JwtSigner;
import cm.lightway.auth.session.application.gateways.PublicKeyDirectory;
import cm.lightway.auth.session.application.services.SessionTokenService;
import cm.lightway.auth.session.application.usecases.commands.login.Login;
import cm.lightway.auth.session.application.usecases.commands.logout.Logout;
import cm.lightway.auth.session.application.usecases.commands.refreshtoken.RefreshToken;
import cm.lightway.auth.session.application.usecases.commands.revokeusersessions.RevokeUserSessions;
import cm.lightway.auth.session.application.usecases.queries.getpublickeys.GetPublicKeys;
import cm.lightway.auth.session.domain.repositories.RefreshTokenRepository;
import cm.lightway.auth.shared.application.CredentialAccess;
import cm.lightway.auth.shared.application.DomainEventPublisher;
import cm.lightway.auth.shared.application.OpaqueTokenGenerator;
import cm.lightway.auth.shared.application.PasswordHasher;
import cm.lightway.auth.shared.application.TokenIssuer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class SessionModuleConfiguration {

    @Bean
    SessionTokenService sessionTokenService(
            RefreshTokenRepository refreshTokens,
            JwtSigner jwtSigner,
            OpaqueTokenGenerator tokenGenerator,
            Clock clock
    ) {
        return new SessionTokenService(refreshTokens, jwtSigner, tokenGenerator, clock);
    }

    @Bean
    Login login(
            CredentialAccess credentials,
            PasswordHasher passwordHasher,
            TokenIssuer tokenIssuer,
            DomainEventPublisher events,
            Clock clock
    ) {
        return new Login(credentials, passwordHasher, tokenIssuer, events, clock);
    }

    @Bean
    RefreshToken refreshToken(
            RefreshTokenRepository refreshTokens,
            CredentialAccess credentials,
            SessionTokenService sessionTokenService,
            Clock clock
    ) {
        return new RefreshToken(refreshTokens, credentials, sessionTokenService, clock);
    }

    @Bean
    Logout logout(RefreshTokenRepository refreshTokens, Clock clock) {
        return new Logout(refreshTokens, clock);
    }

    @Bean
    RevokeUserSessions revokeUserSessions(RefreshTokenRepository refreshTokens, Clock clock) {
        return new RevokeUserSessions(refreshTokens, clock);
    }

    @Bean
    GetPublicKeys getPublicKeys(PublicKeyDirectory publicKeyDirectory) {
        return new GetPublicKeys(publicKeyDirectory);
    }
}
