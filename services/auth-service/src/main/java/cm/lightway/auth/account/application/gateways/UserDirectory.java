package cm.lightway.auth.account.application.gateways;

import cm.lightway.auth.account.domain.enums.Role;

import java.util.UUID;

public interface UserDirectory {

    CreatedUser createUser(
            String email,
            String name,
            String phone,
            Role role,
            String correlationId,
            String ipAddress
    );

    void deleteUser(UUID userId, String correlationId);

    void assignRole(UUID userId, Role role, String correlationId);

    record CreatedUser(UUID userId, String email, Role role, String status) {
    }
}
