package cm.lightway.utilisateurs.user.infrastructure.api.responses;

import cm.lightway.utilisateurs.user.application.UserDetails;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String name,
        String phone,
        String role,
        String status,
        String suspensionReason,
        String photoUrl,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt
) {

    public static UserResponse from(UserDetails user) {
        return new UserResponse(
                user.id(),
                user.email(),
                user.name(),
                user.phone(),
                user.role(),
                user.status(),
                user.suspensionReason(),
                user.photoUrl(),
                user.createdAt(),
                user.updatedAt(),
                user.deletedAt()
        );
    }
}
