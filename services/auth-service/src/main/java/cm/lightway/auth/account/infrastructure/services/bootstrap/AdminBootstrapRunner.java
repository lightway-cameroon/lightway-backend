package cm.lightway.auth.account.infrastructure.services.bootstrap;

import cm.lightway.auth.account.application.usecases.commands.register.Register;
import cm.lightway.auth.account.application.usecases.commands.register.RegisterInput;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.BootstrapProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final CredentialRepository credentials;
    private final Register register;
    private final AuthProperties properties;
    private volatile boolean bootstrapCompleted;

    public AdminBootstrapRunner(
            CredentialRepository credentials,
            Register register,
            AuthProperties properties
    ) {
        this.credentials = credentials;
        this.register = register;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        attemptBootstrap();
    }

    @Scheduled(initialDelay = 30_000L, fixedDelay = 30_000L)
    @Transactional
    public void retryBootstrap() {
        attemptBootstrap();
    }

    private synchronized void attemptBootstrap() {
        if (bootstrapCompleted) {
            return;
        }
        BootstrapProperties bootstrap = properties.bootstrap();
        if (bootstrap == null
                || isBlank(bootstrap.adminEmail())
                || isBlank(bootstrap.adminPassword())) {
            bootstrapCompleted = true;
            return;
        }
        if (credentials.existsByRole(Role.ADMINISTRATEUR)) {
            bootstrapCompleted = true;
            return;
        }
        String adminName = isBlank(bootstrap.adminName()) ? "Administrateur LightWay" : bootstrap.adminName().trim();
        try {
            register.execute(new RegisterInput(
                    bootstrap.adminEmail().trim(),
                    adminName,
                    null,
                    bootstrap.adminPassword(),
                    Role.ADMINISTRATEUR,
                    "bootstrap-admin",
                    null
            ));
            bootstrapCompleted = true;
            log.info("Premier compte administrateur amorcé");
        } catch (RuntimeException exception) {
            log.warn("Amorçage du premier administrateur différé : {}", exception.getMessage());
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
