package cm.lightway.navigation_service.roadnetwork.application;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatedefaultlimit.UpdateDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatedefaultlimit.UpdateDefaultLimitInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.getdefaultlimits.GetDefaultLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.getdefaultlimits.GetDefaultLimitsInput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidRoadDataException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitAudit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DefaultLimitsUseCasesTest {

    private static final UUID AUTHOR_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-12-29T20:00:00Z");

    private final DefaultLimitRepository repository = mock(DefaultLimitRepository.class);
    private final DefaultLimitAudit audit = mock(DefaultLimitAudit.class);
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    void returnsDefaultLimitsInRoadTypeOrder() {
        RoadDefaultLimit primary = new RoadDefaultLimit(RoadType.PRIMAIRE, 90, AUTHOR_ID, NOW);
        RoadDefaultLimit motorway = new RoadDefaultLimit(RoadType.AUTOROUTE, 110, AUTHOR_ID, NOW);
        when(repository.findAll()).thenReturn(List.of(primary, motorway));

        var result = new GetDefaultLimits(repository).execute(new GetDefaultLimitsInput());

        assertEquals(List.of(motorway, primary), result.limits());
    }

    @Test
    void updatesDefaultLimitWithCurrentAuthorAndTimeAndAuditsTheChange() {
        when(repository.save(any(RoadDefaultLimit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = new UpdateDefaultLimit(repository, audit, clock)
                .execute(new UpdateDefaultLimitInput(RoadType.PRIMAIRE, 100, AUTHOR_ID));

        assertEquals(100, result.limit().limitKmh());
        assertEquals(AUTHOR_ID, result.limit().updatedBy());
        assertEquals(NOW, result.limit().updatedAt());
        verify(audit).record(RoadType.PRIMAIRE, 100, AUTHOR_ID);
    }

    @Test
    void rejectsDefaultLimitOutsideAllowedSpeedRange() {
        assertThrows(InvalidRoadDataException.class,
                () -> new UpdateDefaultLimit(repository, audit, clock)
                        .execute(new UpdateDefaultLimitInput(RoadType.PRIMAIRE, 131, AUTHOR_ID)));

        verifyNoInteractions(repository, audit);
    }
}