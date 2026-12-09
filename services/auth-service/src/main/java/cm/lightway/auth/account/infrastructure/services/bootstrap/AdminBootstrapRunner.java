package cm.lightway.auth.account.infrastructure.services.bootstrap;

import cm.lightway.auth.account.application.gateways.UserDirectory;
import cm.lightway.auth.account.application.usecases.commands.register.Register;
import cm.lightway.auth.account.application.usecases.commands.register.RegisterInput;
import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.shared.domain.valueobjects.Email;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.BootstrapProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final CredentialRepository credentials;
    private final Register register;
    private final UserDirectory userDirectory;
    private final AuthProperties properties;

    public AdminBootstrapRunner(
            CredentialRepository credentials,
            Register register,
            UserDirectory userDirectory,
            AuthProperties properties
    ) {
        this.credentials = credentials;
        this.register = register;
        this.userDirectory = userDirectory;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        BootstrapProperties bootstrap = properties.bootstrap();
        if (bootstrap == null
                || isBlank(bootstrap.adminEmail())
                || isBlank(bootstrap.adminPassword())) {
            return;
        }
        if (credentials.existsByRole(Role.SUPER_ADMINISTRATEUR)) {
            return;
        }
        String adminName = isBlank(bootstrap.adminName()) ? "Administrateur LightWay" : bootstrap.adminName().trim();
        try {
            var existing = credentials.findByEmail(Email.of(bootstrap.adminEmail().trim()).value());
            if (existing.isPresent()) {
                promoteExistingAdministrator(existing.get());
                return;
            }
            register.execute(new RegisterInput(
                    bootstrap.adminEmail().trim(),
                    adminName,
                    null,
                    bootstrap.adminPassword(),
                    Role.SUPER_ADMINISTRATEUR,
                    "bootstrap-admin",
                    null
            ));
            log.info("Premier compte super administrateur amorcé");
        } catch (RuntimeException exception) {
            log.warn("Amorçage du super administrateur différé : {}", exception.getMessage());
        }
    }

    private void promoteExistingAdministrator(Credential current) {
        if (current.role() != Role.ADMINISTRATEUR) {
            log.warn("L'e-mail d'amorçage existe déjà avec le rôle {}, super administrateur non créé", current.role());
            return;
        }
        userDirectory.assignRole(current.userId(), Role.SUPER_ADMINISTRATEUR, "bootstrap-admin");
        credentials.save(current.withRole(Role.SUPER_ADMINISTRATEUR, Instant.now()));
        log.info("Compte d'amorçage promu super administrateur");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
