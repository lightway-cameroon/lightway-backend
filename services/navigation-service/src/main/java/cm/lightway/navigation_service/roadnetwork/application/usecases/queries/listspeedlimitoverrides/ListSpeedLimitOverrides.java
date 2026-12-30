package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listspeedlimitoverrides;

import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidRoadDataException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;

public final class ListSpeedLimitOverrides {

    private final SpeedOverrideRepository overrideRepository;

    public ListSpeedLimitOverrides(SpeedOverrideRepository overrideRepository) {
        this.overrideRepository = overrideRepository;
    }

    public ListSpeedLimitOverridesOutput execute(ListSpeedLimitOverridesInput input) {
        if (input.page() < 0 || input.size() < 1 || input.size() > 100) {
            throw new InvalidRoadDataException("La pagination doit utiliser une page positive et une taille entre 1 et 100");
        }
        return new ListSpeedLimitOverridesOutput(
                overrideRepository.findAll(input.active(), input.page(), input.size()),
                overrideRepository.count(input.active()),
                input.page(),
                input.size());
    }
}