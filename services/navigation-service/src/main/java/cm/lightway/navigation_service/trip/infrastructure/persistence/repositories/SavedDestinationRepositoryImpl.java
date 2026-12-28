package cm.lightway.navigation_service.trip.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.trip.domain.entities.SavedDestination;
import cm.lightway.navigation_service.trip.domain.repositories.SavedDestinationRepository;
import cm.lightway.navigation_service.trip.infrastructure.persistence.entities.SavedDestinationModel;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SavedDestinationRepositoryImpl implements SavedDestinationRepository {
    private final SavedDestinationJpaRepository jpa;

    public SavedDestinationRepositoryImpl(SavedDestinationJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public SavedDestination save(SavedDestination destination) {
        return toDomain(jpa.save(toModel(destination)));
    }

    @Override
    public List<SavedDestination> findByUserIdOrderByAddedAtDesc(UUID userId) {
        return jpa.findByUserIdOrderByAddedAtDesc(userId).stream()
                .map(this::toDomain).toList();
    }

    @Override
    public Optional<SavedDestination> findByIdAndUserId(UUID id, UUID userId) {
        return jpa.findByIdAndUserId(id, userId).map(this::toDomain);
    }

    @Override
    public long countByUserId(UUID userId) {
        return jpa.countByUserId(userId);
    }

    @Override
    public void delete(SavedDestination destination) {
        jpa.deleteById(destination.getId());
    }

    private SavedDestinationModel toModel(SavedDestination destination) {
        SavedDestinationModel model = new SavedDestinationModel();
        model.setId(destination.getId());
        model.setUserId(destination.getUserId());
        model.setLabel(destination.getLabel());
        model.setName(destination.getName());
        model.setAddress(destination.getAddress());
        model.setPlaceType(destination.getPlaceType());
        model.setLatitude(destination.getLatitude());
        model.setLongitude(destination.getLongitude());
        model.setAddedAt(destination.getAddedAt());
        return model;
    }

    private SavedDestination toDomain(SavedDestinationModel model) {
        return new SavedDestination(model.getId(), model.getUserId(), model.getLabel(),
                model.getName(), model.getAddress(), model.getPlaceType(), model.getLatitude(),
                model.getLongitude(), model.getAddedAt());
    }
}
