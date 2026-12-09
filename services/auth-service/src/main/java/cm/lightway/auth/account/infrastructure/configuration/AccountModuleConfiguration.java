package cm.lightway.auth.account.infrastructure.configuration;

import cm.lightway.auth.account.application.gateways.UserDirectory;
import cm.lightway.auth.account.application.usecases.commands.createstaffcredential.CreateStaffCredential;
import cm.lightway.auth.account.application.usecases.commands.deletecredential.DeleteCredential;
import cm.lightway.auth.account.application.usecases.commands.register.Register;
import cm.lightway.auth.account.application.usecases.commands.syncaccountstatus.SyncAccountStatus;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.shared.application.DomainEventPublisher;
import cm.lightway.auth.shared.application.PasswordHasher;
import cm.lightway.auth.shared.application.SessionRevoker;
import cm.lightway.auth.shared.application.TokenIssuer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AccountModuleConfiguration {

    @Bean
    Register register(
            CredentialRepository credentials,
            UserDirectory userDirectory,
            PasswordHasher passwordHasher,
            TokenIssuer tokenIssuer,
            DomainEventPublisher events,
            Clock clock
    ) {
        return new Register(credentials, userDirectory, passwordHasher, tokenIssuer, events, clock);
    }

    @Bean
    SyncAccountStatus syncAccountStatus(
            CredentialRepository credentials,
            SessionRevoker sessionRevoker,
            Clock clock
    ) {
        return new SyncAccountStatus(credentials, sessionRevoker, clock);
    }

    @Bean
    CreateStaffCredential createStaffCredential(
            CredentialRepository credentials,
            PasswordHasher passwordHasher,
            Clock clock
    ) {
        return new CreateStaffCredential(credentials, passwordHasher, clock);
    }

    @Bean
    DeleteCredential deleteCredential(
            CredentialRepository credentials,
            SessionRevoker sessionRevoker,
            Clock clock
    ) {
        return new DeleteCredential(credentials, sessionRevoker, clock);
    }
}
