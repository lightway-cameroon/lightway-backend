package cm.lightway.auth.support;

import cm.lightway.auth.account.application.gateways.UserDirectory;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.exceptions.EmailAlreadyUsedException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FakeUserDirectory implements UserDirectory {

    private final Map<UUID, CreatedUser> users = new LinkedHashMap<>();
    private final List<UUID> compensatedUserIds = new ArrayList<>();

    @Override
    public CreatedUser createUser(
            String email,
            String name,
            String phone,
            Role role,
            String correlationId,
            String ipAddress
    ) {
        System.out.println("start creqting user");
        boolean exists = users.values().stream().anyMatch(user -> user.email().equals(email));
        if (exists) {
            throw new EmailAlreadyUsedException();
        }
        System.out.println("creqting user after existing verficqtion");
        UUID id = UUID.randomUUID();
        CreatedUser created = new CreatedUser(id, email, role, "ACTIF");
        users.put(id, created);
        System.out.println("create user end");
        return created;
    }

    @Override
    public void deleteUser(UUID userId, String correlationId) {
        users.remove(userId);
        compensatedUserIds.add(userId);
    }

    @Override
    public void assignRole(UUID userId, Role role, String correlationId) {
        CreatedUser current = users.get(userId);
        if (current == null) {
            return;
        }
        users.put(userId, new CreatedUser(current.userId(), current.email(), role, current.status()));
    }

    public List<UUID> compensatedUserIds() {
        return List.copyOf(compensatedUserIds);
    }

    public int activeCount() {
        return users.size();
    }
}
