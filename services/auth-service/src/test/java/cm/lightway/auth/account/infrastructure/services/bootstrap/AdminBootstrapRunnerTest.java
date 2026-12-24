package cm.lightway.auth.account.infrastructure.services.bootstrap;

import cm.lightway.auth.account.application.usecases.commands.register.Register;
import cm.lightway.auth.account.application.usecases.commands.register.RegisterInput;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminBootstrapRunnerTest {

    @Test
    void retriesBootstrapAfterTemporaryUserDirectoryFailure() {
        CredentialRepository credentials = mock(CredentialRepository.class);
        Register register = mock(Register.class);
        AuthProperties properties = new AuthProperties(
                null,
                null,
                0,
                null,
                null,
                new AuthProperties.BootstrapProperties(
                        "admin@example.cm", "Administrateur LightWay", "changeme-me"),
                null,
                null
        );
        when(credentials.existsByRole(Role.ADMINISTRATEUR)).thenReturn(false, false);
        when(register.execute(any(RegisterInput.class)))
                .thenThrow(new IllegalStateException("Service Utilisateurs indisponible"))
                .thenReturn(null);
        AdminBootstrapRunner runner = new AdminBootstrapRunner(credentials, register, properties);

        runner.run(null);
        runner.retryBootstrap();
        runner.retryBootstrap();

        verify(register, times(2)).execute(any(RegisterInput.class));
    }
}