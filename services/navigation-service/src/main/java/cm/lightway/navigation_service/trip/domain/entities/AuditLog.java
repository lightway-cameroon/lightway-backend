package cm.lightway.navigation_service.trip.domain.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "trip_audit_log")
public class AuditLog {
    @Id
    @Column(name = "audit_id")
    private UUID id;

    @Column(nullable = false)
    private String action;

    @Column(name = "target_type", nullable = false)
    private String targetType;

    @Column(name = "target_id")
    private String targetId;

    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, Object> details;

    @Column(nullable = false)
    private Instant occurredAt;

    protected AuditLog() {
    }

    public AuditLog(UUID id, String action, String targetType, String targetId, UUID authorId,
                    Map<String, Object> details) {
        this.id = id;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.authorId = authorId;
        this.details = details == null ? Map.of() : Map.copyOf(details);
        this.occurredAt = Instant.now();
    }
}
