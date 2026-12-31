package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.getdefaultlimits;

import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitRepository;

public final class GetDefaultLimits {

    private final DefaultLimitRepository defaultLimitRepository;

    public GetDefaultLimits(DefaultLimitRepository defaultLimitRepository) {
        this.defaultLimitRepository = defaultLimitRepository;
    }

    public GetDefaultLimitsOutput execute(GetDefaultLimitsInput input) {
        return new GetDefaultLimitsOutput(defaultLimitRepository.findAll().stream()
                .sorted((first, second) -> first.roadType().compareTo(second.roadType()))
                .toList());
    }
}