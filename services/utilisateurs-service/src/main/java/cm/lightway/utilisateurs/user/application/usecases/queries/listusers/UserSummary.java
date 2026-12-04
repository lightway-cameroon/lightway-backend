package cm.lightway.utilisateurs.user.application.usecases.queries.listusers;

import cm.lightway.utilisateurs.user.domain.entities.User;

import java.time.Instant;
import java.util.UUID;

public record UserSummary(
        UUID id,
        String email,
        String name,
        String phone,
        String role,
        String status,
        Instant createdAt
) {

    public static UserSummary from(User user) {
        return new UserSummary(
                user.id(),
                user.email().value(),
                user.name().value(),
                user.phone() == null ? null : user.phone().value(),
                user.role().name(),
                user.status().name(),
                user.createdAt()
        );
    }
}
