package cm.lightway.navigation_service.trip.domain.entities;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class AuditLog {
    private UUID id;
    private String action;
    private String targetType;
    private String targetId;
    private UUID authorId;
    private Map<String, Object> details;
    private Instant occurredAt;

    public AuditLog(UUID id, String action, String targetType, String targetId, UUID authorId,
                    Map<String, Object> details) {
        this(id, action, targetType, targetId, authorId, details, Instant.now());
    }

    public AuditLog(UUID id, String action, String targetType, String targetId, UUID authorId,
                    Map<String, Object> details, Instant occurredAt) {
        this.id = id;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.authorId = authorId;
        this.details = details == null ? Map.of() : Map.copyOf(details);
        this.occurredAt = occurredAt;
    }

    public UUID getId() { return id; }
    public String getAction() { return action; }
    public String getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public UUID getAuthorId() { return authorId; }
    public Map<String, Object> getDetails() { return details; }
    public Instant getOccurredAt() { return occurredAt; }
}
