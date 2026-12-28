package cm.lightway.utilisateurs.user.application;

import cm.lightway.utilisateurs.user.domain.entities.User;

import java.time.Instant;
import java.util.UUID;

public record UserDetails(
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

    public static UserDetails from(User user) {
        return new UserDetails(
                user.id(),
                user.email().value(),
                user.name().value(),
                user.phone() == null ? null : user.phone().value(),
                user.role().name(),
                user.status().name(),
                user.suspensionReason(),
                user.hasPhoto() ? "/users/" + user.id() + "/photo" : null,
                user.createdAt(),
                user.updatedAt(),
                user.deletedAt()
        );
    }
}
