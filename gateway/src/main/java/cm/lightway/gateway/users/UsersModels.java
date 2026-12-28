package cm.lightway.gateway.users;

import java.util.List;

public final class UsersModels {
    private UsersModels() {}

    public record User(
        String id,
        String email,
        String name,
        String phone,
        String role,
        String status,
        String suspensionReason,
        String photoUrl,
        String createdAt,
        String updatedAt,
        String deletedAt) {}

    public record Consent(
        String purpose,
        Boolean accepted,
        String textVersion,
        String decidedAt) {}

    public record AuditLog(
        String id,
        String actorId,
        String actorRole,
        String action,
        String targetType,
        String targetId,
        String details,
        String ipAddress,
        String occurredAt) {}

    public record Page<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {}

    public record UpdateProfileInput(
        String name,
        String phone) {}
}
