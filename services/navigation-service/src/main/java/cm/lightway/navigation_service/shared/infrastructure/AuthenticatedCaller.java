package cm.lightway.navigation_service.shared.infrastructure;

import java.util.UUID;

public record AuthenticatedCaller(UUID id, String role) {
}
