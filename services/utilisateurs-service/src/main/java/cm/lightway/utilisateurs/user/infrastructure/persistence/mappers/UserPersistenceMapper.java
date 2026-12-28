package cm.lightway.utilisateurs.user.infrastructure.persistence.mappers;

import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.valueobjects.Email;
import cm.lightway.utilisateurs.user.domain.valueobjects.PersonName;
import cm.lightway.utilisateurs.user.domain.valueobjects.PhoneNumber;
import cm.lightway.utilisateurs.user.infrastructure.persistence.entities.UserPersistenceModel;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {

    public User toDomain(UserPersistenceModel model) {
        return User.restore(
                model.getId(),
                new Email(model.getEmail()),
                new PersonName(model.getName()),
                model.getPhone() == null ? null : new PhoneNumber(model.getPhone()),
                model.getRole(),
                model.getStatus(),
                model.getSuspensionReason(),
                model.getPhotoContentType(),
                model.getPhotoUpdatedAt(),
                model.getCreatedAt(),
                model.getUpdatedAt(),
                model.getDeletedAt()
        );
    }

    public UserPersistenceModel toModel(User user) {
        UserPersistenceModel model = new UserPersistenceModel();
        model.setId(user.id());
        model.setEmail(user.email().value());
        model.setName(user.name().value());
        model.setPhone(user.phone() == null ? null : user.phone().value());
        model.setRole(user.role());
        model.setStatus(user.status());
        model.setSuspensionReason(user.suspensionReason());
        model.setPhotoContentType(user.photoContentType());
        model.setPhotoUpdatedAt(user.photoUpdatedAt());
        model.setCreatedAt(user.createdAt());
        model.setUpdatedAt(user.updatedAt());
        model.setDeletedAt(user.deletedAt());
        return model;
    }
}
