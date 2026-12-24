package cm.lightway.utilisateurs.user.domain.events;

import cm.lightway.utilisateurs.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class UserEvents {

    private UserEvents() {
    }

    public static final class UserCreated extends DomainEvent {

        public static final String TYPE = "user.created";

        private final UUID userId;
        private final String email;
        private final String name;
        private final String role;
        private final String status;

        public UserCreated(
                UUID eventId,
                Instant occurredAt,
                String correlationId,
                String ipAddress,
                UUID userId,
                String email,
                String role,
                String status
        ) {
            this(eventId, occurredAt, correlationId, ipAddress, userId, email, null, role, status);
        }

        public UserCreated(
                UUID eventId,
                Instant occurredAt,
                String correlationId,
                String ipAddress,
                UUID userId,
                String email,
                String name,
                String role,
                String status
        ) {
            super(eventId, TYPE, 1, occurredAt, correlationId, ipAddress);
            this.userId = userId;
            this.email = email;
            this.name = name;
            this.role = role;
            this.status = status;
        }

        public UUID userId() {
            return userId;
        }

        public String email() {
            return email;
        }

        public String name() {
            return name;
        }

        public String role() {
            return role;
        }

        public String status() {
            return status;
        }

        @Override
        public Map<String, Object> integrationData() {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("userId", userId.toString());
            data.put("email", email);
            if (name != null && !name.isBlank()) {
                data.put("name", name);
            }
            data.put("role", role);
            data.put("status", status);
            return data;
        }
    }

    public static final class UserProfileUpdated extends DomainEvent {

        public static final String TYPE = "user.profile-updated";

        private final UUID userId;
        private final UUID actorId;
        private final String actorRole;
        private final List<String> fields;

        public UserProfileUpdated(
                UUID eventId,
                Instant occurredAt,
                String correlationId,
                String ipAddress,
                UUID userId,
                UUID actorId,
                String actorRole,
                List<String> fields
        ) {
            super(eventId, TYPE, 1, occurredAt, correlationId, ipAddress);
            this.userId = userId;
            this.actorId = actorId;
            this.actorRole = actorRole;
            this.fields = List.copyOf(fields);
        }

        public UUID userId() {
            return userId;
        }

        public UUID actorId() {
            return actorId;
        }

        public String actorRole() {
            return actorRole;
        }

        public List<String> fields() {
            return fields;
        }

        @Override
        public Map<String, Object> integrationData() {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("userId", userId.toString());
            data.put("fields", fields);
            return data;
        }
    }

    public static final class UserSuspended extends DomainEvent {

        public static final String TYPE = "user.status-changed";

        private final UUID userId;
        private final String oldStatus;
        private final String newStatus;
        private final UUID actorId;
        private final String actorRole;
        private final String reason;

        public UserSuspended(
                UUID eventId,
                Instant occurredAt,
                String correlationId,
                String ipAddress,
                UUID userId,
                String oldStatus,
                String newStatus,
                UUID actorId,
                String actorRole,
                String reason
        ) {
            super(eventId, TYPE, 1, occurredAt, correlationId, ipAddress);
            this.userId = userId;
            this.oldStatus = oldStatus;
            this.newStatus = newStatus;
            this.actorId = actorId;
            this.actorRole = actorRole;
            this.reason = reason;
        }

        public UUID userId() {
            return userId;
        }

        public String oldStatus() {
            return oldStatus;
        }

        public String newStatus() {
            return newStatus;
        }

        public UUID actorId() {
            return actorId;
        }

        public String actorRole() {
            return actorRole;
        }

        public String reason() {
            return reason;
        }

        @Override
        public Map<String, Object> integrationData() {
            return statusData(userId, oldStatus, newStatus, actorId, reason);
        }
    }

    public static final class UserReactivated extends DomainEvent {

        public static final String TYPE = "user.status-changed";

        private final UUID userId;
        private final String oldStatus;
        private final String newStatus;
        private final UUID actorId;
        private final String actorRole;

        public UserReactivated(
                UUID eventId,
                Instant occurredAt,
                String correlationId,
                String ipAddress,
                UUID userId,
                String oldStatus,
                String newStatus,
                UUID actorId,
                String actorRole
        ) {
            super(eventId, TYPE, 1, occurredAt, correlationId, ipAddress);
            this.userId = userId;
            this.oldStatus = oldStatus;
            this.newStatus = newStatus;
            this.actorId = actorId;
            this.actorRole = actorRole;
        }

        public UUID userId() {
            return userId;
        }

        public String oldStatus() {
            return oldStatus;
        }

        public String newStatus() {
            return newStatus;
        }

        public UUID actorId() {
            return actorId;
        }

        public String actorRole() {
            return actorRole;
        }

        @Override
        public Map<String, Object> integrationData() {
            return statusData(userId, oldStatus, newStatus, actorId, null);
        }
    }

    public static final class UserDeleted extends DomainEvent {

        public static final String TYPE = "user.deleted";

        private final UUID userId;
        private final UUID actorId;
        private final String actorRole;
        private final String cause;

        public UserDeleted(
                UUID eventId,
                Instant occurredAt,
                String correlationId,
                String ipAddress,
                UUID userId,
                UUID actorId,
                String actorRole,
                String cause
        ) {
            super(eventId, TYPE, 1, occurredAt, correlationId, ipAddress);
            this.userId = userId;
            this.actorId = actorId;
            this.actorRole = actorRole;
            this.cause = cause;
        }

        public UUID userId() {
            return userId;
        }

        public UUID actorId() {
            return actorId;
        }

        public String actorRole() {
            return actorRole;
        }

        public String cause() {
            return cause;
        }

        @Override
        public Map<String, Object> integrationData() {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("userId", userId.toString());
            if (actorId != null) {
                data.put("actorId", actorId.toString());
            }
            data.put("cause", cause);
            return data;
        }
    }

    private static Map<String, Object> statusData(
            UUID userId,
            String oldStatus,
            String newStatus,
            UUID actorId,
            String reason
    ) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", userId.toString());
        data.put("oldStatus", oldStatus);
        data.put("newStatus", newStatus);
        data.put("actorId", actorId.toString());
        if (reason != null) {
            data.put("reason", reason);
        }
        return data;
    }
}
