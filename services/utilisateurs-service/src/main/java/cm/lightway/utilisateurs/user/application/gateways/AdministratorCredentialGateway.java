package cm.lightway.utilisateurs.user.application.gateways;

import java.util.UUID;

public interface AdministratorCredentialGateway {

    void create(UUID userId, String email, String password, String correlationId);
}
