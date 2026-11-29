package cm.lightway.utilisateurs.shared.infrastructure.security;

import java.util.UUID;

public record AuthenticatedCaller(UUID id, String role) {
}
