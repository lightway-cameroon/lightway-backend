package cm.lightway.utilisateurs.audit.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.audit.domain.entities.AuditEntry;
import cm.lightway.utilisateurs.audit.domain.repositories.AuditRepository;
import cm.lightway.utilisateurs.audit.domain.repositories.AuditSearchCriteria;
import cm.lightway.utilisateurs.audit.infrastructure.persistence.entities.AuditLogModel;
import cm.lightway.utilisateurs.shared.domain.PageResult;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class AuditRepositoryImpl implements AuditRepository {

    private final AuditLogJpaRepository jpa;

    public AuditRepositoryImpl(AuditLogJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void append(AuditEntry entry) {
        if (jpa.existsById(entry.id())) {
            throw new IllegalStateException("Une entrée d'audit ne se modifie pas");
        }
        AuditLogModel model = new AuditLogModel();
        model.setId(entry.id());
        model.setActorId(entry.actorId());
        model.setActorRole(entry.actorRole());
        model.setAction(entry.action());
        model.setTargetType(entry.targetType());
        model.setTargetId(entry.targetId());
        model.setDetails(entry.details());
        model.setIpAddress(entry.ipAddress());
        model.setOccurredAt(entry.occurredAt());
        jpa.save(model);
    }

    @Override
    public PageResult<AuditEntry> search(AuditSearchCriteria criteria) {
        var page = jpa.findAll(specification(criteria), PageRequest.of(
                criteria.page().page(),
                criteria.page().size(),
                Sort.by(Sort.Direction.DESC, "occurredAt")
        ));
        return new PageResult<>(
                page.getContent().stream().map(this::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements()
        );
    }

    private Specification<AuditLogModel> specification(AuditSearchCriteria criteria) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (criteria.action() != null) {
                predicates.add(builder.equal(root.get("action"), criteria.action()));
            }
            if (criteria.targetType() != null) {
                predicates.add(builder.equal(root.get("targetType"), criteria.targetType()));
            }
            if (criteria.from() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("occurredAt"), criteria.from()));
            }
            if (criteria.to() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("occurredAt"), criteria.to()));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private AuditEntry toDomain(AuditLogModel model) {
        return new AuditEntry(
                model.getId(),
                model.getActorId(),
                model.getActorRole(),
                model.getAction(),
                model.getTargetType(),
                model.getTargetId(),
                model.getDetails(),
                model.getIpAddress(),
                model.getOccurredAt()
        );
    }
}
