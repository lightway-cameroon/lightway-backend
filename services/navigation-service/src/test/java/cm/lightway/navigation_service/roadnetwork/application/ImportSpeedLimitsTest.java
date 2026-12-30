package cm.lightway.navigation_service.roadnetwork.application;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.importspeedlimits.ImportSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.importspeedlimits.ImportSpeedLimitsInput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportEntry;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportIssue;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportParseResult;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.enums.SpeedLimitImportFormat;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ImportFileTooLargeException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitImportParser;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideAudit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ImportSpeedLimitsTest {

    private static final UUID AUTHOR_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-12-29T20:00:00Z");
    private static final GeoPoint MATCHED_POINT = GeoPoint.of(3.8, 11.5);
    private static final RoadSegment SEGMENT = new RoadSegment(
            UUID.randomUUID(), UUID.randomUUID(), 1L,
            List.of(MATCHED_POINT, GeoPoint.of(3.81, 11.51)), RoadType.PRIMAIRE,
            null, false, null, NOW);

    private final SpeedLimitImportParser parser = mock(SpeedLimitImportParser.class);
    private final RoadSegmentRepository segments = mock(RoadSegmentRepository.class);
    private final SpeedOverrideRepository overrides = mock(SpeedOverrideRepository.class);
    private final SpeedOverrideAudit audit = mock(SpeedOverrideAudit.class);
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    void importsValidLinesAndReportsMissingSegmentsAndParserErrors() {
        when(parser.parse("payload", SpeedLimitImportFormat.CSV)).thenReturn(new SpeedLimitImportParseResult(
                List.of(
                        new SpeedLimitImportEntry(2, 3.8, 11.5, 50, "Travaux"),
                        new SpeedLimitImportEntry(3, 3.9, 11.6, 70, null)),
                List.of(new SpeedLimitImportIssue(4, "LIGNE_CSV_INVALIDE"))));
        when(segments.findNearestWithin25Meters(MATCHED_POINT)).thenReturn(Optional.of(SEGMENT));
        when(segments.findNearestWithin25Meters(GeoPoint.of(3.9, 11.6))).thenReturn(Optional.empty());
        when(overrides.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = useCase(1000, 10).execute(
                new ImportSpeedLimitsInput("payload", SpeedLimitImportFormat.CSV, AUTHOR_ID));

        assertEquals(1, result.imported());
        assertEquals(2, result.rejected());
        assertEquals(List.of("AUCUN_TRONCON", "LIGNE_CSV_INVALIDE"),
                result.errors().stream().map(SpeedLimitImportIssue::reason).toList());
        verify(audit).record(eq("SPEED_LIMIT_OVERRIDE_IMPORTED"), any(UUID.class), eq(AUTHOR_ID), anyMap());
    }

    @Test
    void stopsBeforeParsingWhenFileSizeExceedsConfiguration() {
        assertThrows(ImportFileTooLargeException.class,
                () -> useCase(3, 10).execute(
                        new ImportSpeedLimitsInput("payload", SpeedLimitImportFormat.CSV, AUTHOR_ID)));

        verifyNoInteractions(parser, segments, overrides, audit);
    }

    @Test
    void rejectsRowsBeyondConfiguredLineCountButImportsEarlierRows() {
        when(parser.parse("payload", SpeedLimitImportFormat.CSV)).thenReturn(new SpeedLimitImportParseResult(
                List.of(
                        new SpeedLimitImportEntry(1, 3.8, 11.5, 50, null),
                        new SpeedLimitImportEntry(2, 3.8, 11.5, 60, null),
                        new SpeedLimitImportEntry(3, 3.8, 11.5, 70, null)),
                List.of()));
        when(segments.findNearestWithin25Meters(MATCHED_POINT)).thenReturn(Optional.of(SEGMENT));
        when(overrides.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = useCase(1000, 2).execute(
                new ImportSpeedLimitsInput("payload", SpeedLimitImportFormat.CSV, AUTHOR_ID));

        assertEquals(2, result.imported());
        assertEquals(1, result.rejected());
        assertEquals("LIMITE_LIGNES_DEPASSEE", result.errors().getFirst().reason());
        assertEquals(3, result.errors().getFirst().line());
    }

    @Test
    void reimportUpdatesTheActiveOverrideAndAuditsThePreviousLimit() {
        UUID overrideId = UUID.randomUUID();
        AtomicReference<RoadSpeedOverride> activeOverride = new AtomicReference<>(new RoadSpeedOverride(
                overrideId, SEGMENT.id(), 50, true, "Ancienne limite", UUID.randomUUID(), NOW.minusSeconds(60)));
        when(parser.parse("payload", SpeedLimitImportFormat.CSV)).thenReturn(new SpeedLimitImportParseResult(
                List.of(new SpeedLimitImportEntry(2, 3.8, 11.5, 60, "Travaux")), List.of()));
        when(segments.findNearestWithin25Meters(MATCHED_POINT)).thenReturn(Optional.of(SEGMENT));
        when(overrides.findActiveBySegmentId(SEGMENT.id())).thenAnswer(invocation ->
                Optional.ofNullable(activeOverride.get()));
        when(overrides.save(any())).thenAnswer(invocation -> {
            RoadSpeedOverride saved = invocation.getArgument(0);
            activeOverride.set(saved);
            return saved;
        });

        ImportSpeedLimits importer = useCase(1000, 10);
        importer.execute(new ImportSpeedLimitsInput("payload", SpeedLimitImportFormat.CSV, AUTHOR_ID));
        importer.execute(new ImportSpeedLimitsInput("payload", SpeedLimitImportFormat.CSV, AUTHOR_ID));

        assertEquals(overrideId, activeOverride.get().id());
        assertEquals(60, activeOverride.get().limitKmh());
        assertEquals("Travaux", activeOverride.get().reason());

        ArgumentCaptor<RoadSpeedOverride> savedOverrides = ArgumentCaptor.forClass(RoadSpeedOverride.class);
        verify(overrides, times(2)).save(savedOverrides.capture());
        assertEquals(List.of(overrideId, overrideId),
                savedOverrides.getAllValues().stream().map(RoadSpeedOverride::id).toList());

        verify(audit).record(
                eq("SPEED_LIMIT_OVERRIDE_UPDATED_BY_IMPORT"), eq(overrideId), eq(AUTHOR_ID),
                org.mockito.ArgumentMatchers.argThat(
                        (Map<String, Object> details) -> Integer.valueOf(50).equals(details.get("previousLimitKmh"))));
        verify(audit).record(
                eq("SPEED_LIMIT_OVERRIDE_UPDATED_BY_IMPORT"), eq(overrideId), eq(AUTHOR_ID),
                org.mockito.ArgumentMatchers.argThat(
                        (Map<String, Object> details) -> Integer.valueOf(60).equals(details.get("previousLimitKmh"))));
    }

    private ImportSpeedLimits useCase(long maxFileSize, int maxLines) {
        return new ImportSpeedLimits(parser, segments, overrides, audit, clock, maxFileSize, maxLines);
    }
}