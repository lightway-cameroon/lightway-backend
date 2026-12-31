package cm.lightway.navigation_service.roadnetwork.application;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.createspeedlimitoverride.CreateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.createspeedlimitoverride.CreateSpeedLimitOverrideInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.deactivatespeedlimitoverride.DeactivateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.deactivatespeedlimitoverride.DeactivateSpeedLimitOverrideInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatespeedlimitoverride.UpdateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatespeedlimitoverride.UpdateSpeedLimitOverrideInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listspeedlimitoverrides.ListSpeedLimitOverrides;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listspeedlimitoverrides.ListSpeedLimitOverridesInput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidRoadDataException;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.SegmentNotFoundException;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.SpeedLimitOverrideNotFoundException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideAudit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SpeedLimitOverrideUseCasesTest {

    private static final UUID SEGMENT_ID = UUID.randomUUID();
    private static final UUID AUTHOR_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-12-29T20:00:00Z");

    private final SpeedOverrideRepository overrides = mock(SpeedOverrideRepository.class);
    private final RoadSegmentRepository segments = mock(RoadSegmentRepository.class);
    private final SpeedOverrideAudit audit = mock(SpeedOverrideAudit.class);
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        when(overrides.save(any(RoadSpeedOverride.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createsOverrideForExistingSegmentAndAuditsTheAuthor() {
        when(segments.findById(SEGMENT_ID)).thenReturn(Optional.of(segment()));

        var result = new CreateSpeedLimitOverride(overrides, segments, audit, clock)
                .execute(new CreateSpeedLimitOverrideInput(SEGMENT_ID, 130, "Travaux", AUTHOR_ID));

        assertEquals(130, result.override().limitKmh());
        assertTrue(result.override().active());
        assertEquals(AUTHOR_ID, result.override().createdBy());
        assertEquals(NOW, result.override().createdAt());
        verify(audit).record(eq("SPEED_LIMIT_OVERRIDE_CREATED"), eq(result.override().id()), eq(AUTHOR_ID), anyMap());
    }

    @Test
    void doesNotCreateOverrideForMissingSegment() {
        when(segments.findById(SEGMENT_ID)).thenReturn(Optional.empty());

        SegmentNotFoundException exception = assertThrows(SegmentNotFoundException.class,
                () -> new CreateSpeedLimitOverride(overrides, segments, audit, clock)
                        .execute(new CreateSpeedLimitOverrideInput(SEGMENT_ID, 50, null, AUTHOR_ID)));

        assertEquals("SEGMENT_NOT_FOUND", exception.code());
        verifyNoInteractions(audit);
    }

    @Test
    void rejectsOverrideOutsideAllowedSpeedRange() {
        when(segments.findById(SEGMENT_ID)).thenReturn(Optional.of(segment()));

        assertThrows(InvalidRoadDataException.class,
                () -> new CreateSpeedLimitOverride(overrides, segments, audit, clock)
                        .execute(new CreateSpeedLimitOverrideInput(SEGMENT_ID, 4, null, AUTHOR_ID)));

        verifyNoInteractions(audit);
    }

    @Test
    void updatesOverrideWithoutChangingItsCreationMetadataAndAuditsTheAction() {
        UUID id = UUID.randomUUID();
        Instant createdAt = NOW.minusSeconds(600);
        RoadSpeedOverride existing = new RoadSpeedOverride(id, SEGMENT_ID, 50, true, "Initial", AUTHOR_ID, createdAt);
        when(overrides.findById(id)).thenReturn(Optional.of(existing));
        when(segments.findById(SEGMENT_ID)).thenReturn(Optional.of(segment()));

        var result = new UpdateSpeedLimitOverride(overrides, segments, audit)
                .execute(new UpdateSpeedLimitOverrideInput(id, 70, "Corrigée", AUTHOR_ID));

        assertEquals(70, result.override().limitKmh());
        assertEquals("Corrigée", result.override().reason());
        assertEquals(AUTHOR_ID, result.override().createdBy());
        assertEquals(createdAt, result.override().createdAt());
        verify(audit).record(eq("SPEED_LIMIT_OVERRIDE_UPDATED"), eq(id), eq(AUTHOR_ID), anyMap());
    }

    @Test
    void updateFailsWhenOverrideDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(overrides.findById(id)).thenReturn(Optional.empty());

        assertThrows(SpeedLimitOverrideNotFoundException.class,
                () -> new UpdateSpeedLimitOverride(overrides, segments, audit)
                        .execute(new UpdateSpeedLimitOverrideInput(id, 70, null, AUTHOR_ID)));

        verifyNoInteractions(audit);
    }

    @Test
    void deactivatesOverrideLogicallyAndAuditsTheAction() {
        UUID id = UUID.randomUUID();
        RoadSpeedOverride existing = new RoadSpeedOverride(id, SEGMENT_ID, 60, true, null, AUTHOR_ID, NOW);
        when(overrides.findById(id)).thenReturn(Optional.of(existing));

        var result = new DeactivateSpeedLimitOverride(overrides, audit)
                .execute(new DeactivateSpeedLimitOverrideInput(id, AUTHOR_ID));

        assertFalse(result.override().active());
        assertEquals(id, result.override().id());
        verify(overrides).save(any(RoadSpeedOverride.class));
        verify(audit).record(eq("SPEED_LIMIT_OVERRIDE_DEACTIVATED"), eq(id), eq(AUTHOR_ID), anyMap());
    }

    @Test
    void listsOverridesWithActiveFilterAndPagination() {
        RoadSpeedOverride override = new RoadSpeedOverride(
                UUID.randomUUID(), SEGMENT_ID, 60, false, null, AUTHOR_ID, NOW);
        when(overrides.findAll(false, 2, 10)).thenReturn(List.of(override));
        when(overrides.count(false)).thenReturn(21L);

        var result = new ListSpeedLimitOverrides(overrides)
                .execute(new ListSpeedLimitOverridesInput(false, 2, 10));

        assertEquals(List.of(override), result.overrides());
        assertEquals(21, result.totalElements());
        assertEquals(2, result.page());
        assertEquals(10, result.size());
    }

    private static RoadSegment segment() {
        return new RoadSegment(SEGMENT_ID, UUID.randomUUID(), 1L,
                List.of(GeoPoint.of(3.8, 11.5), GeoPoint.of(3.81, 11.51)),
                RoadType.PRIMAIRE, null, false, null, NOW);
    }
}