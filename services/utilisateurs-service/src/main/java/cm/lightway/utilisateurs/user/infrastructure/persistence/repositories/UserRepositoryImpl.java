package cm.lightway.utilisateurs.user.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.shared.domain.PageResult;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;
import cm.lightway.utilisateurs.user.domain.repositories.UserSearchCriteria;
import cm.lightway.utilisateurs.user.domain.valueobjects.Email;
import cm.lightway.utilisateurs.user.infrastructure.persistence.entities.UserPersistenceModel;
import cm.lightway.utilisateurs.user.infrastructure.persistence.mappers.UserPersistenceMapper;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository jpa;
    private final UserPersistenceMapper mapper;

    public UserRepositoryImpl(UserJpaRepository jpa, UserPersistenceMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return jpa.findByEmail(email.value()).map(mapper::toDomain);
    }

    @Override
    public User save(User user) {
        return mapper.toDomain(jpa.save(mapper.toModel(user)));
    }

    @Override
    public PageResult<User> search(UserSearchCriteria criteria) {
        var page = jpa.findAll(specification(criteria), PageRequest.of(
                criteria.page().page(),
                criteria.page().size(),
                Sort.by(Sort.Direction.DESC, "createdAt")
        ));
        return new PageResult<>(
                page.getContent().stream().map(mapper::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements()
        );
    }

    private Specification<UserPersistenceModel> specification(UserSearchCriteria criteria) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (criteria.status() != null) {
                predicates.add(builder.equal(root.get("status"), criteria.status()));
            }
            if (criteria.emailContains() != null && !criteria.emailContains().isBlank()) {
                predicates.add(builder.like(
                        builder.lower(root.get("email")),
                        containsPattern(criteria.emailContains()),
                        '\\'
                ));
            }
            if (criteria.excludeUserId() != null) {
                predicates.add(builder.notEqual(root.get("id"), criteria.excludeUserId()));
            }
            if (criteria.excludedRole() != null) {
                predicates.add(builder.notEqual(root.get("role"), criteria.excludedRole()));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    static String containsPattern(String raw) {
        String escaped = raw.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
