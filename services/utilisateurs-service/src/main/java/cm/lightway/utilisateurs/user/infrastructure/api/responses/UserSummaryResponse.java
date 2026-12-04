package cm.lightway.utilisateurs.user.infrastructure.api.responses;

import cm.lightway.utilisateurs.user.application.usecases.queries.listusers.UserSummary;

import java.time.Instant;
import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String email,
        String name,
        String phone,
        String role,
        String status,
        Instant createdAt
) {

    public static UserSummaryResponse from(UserSummary user) {
        return new UserSummaryResponse(
                user.id(),
                user.email(),
                user.name(),
                user.phone(),
                user.role(),
                user.status(),
                user.createdAt()
        );
    }
}
