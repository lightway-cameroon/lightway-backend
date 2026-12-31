package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.importspeedlimits;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportEntry;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportIssue;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportParseResult;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ImportFileTooLargeException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitImportParser;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideAudit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ImportSpeedLimits {

    private static final String NO_SEGMENT = "AUCUN_TRONCON";
    private static final String LINE_LIMIT_EXCEEDED = "LIMITE_LIGNES_DEPASSEE";

    private final SpeedLimitImportParser parser;
    private final RoadSegmentRepository segmentRepository;
    private final SpeedOverrideRepository overrideRepository;
    private final SpeedOverrideAudit audit;
    private final Clock clock;
    private final long maxFileSizeBytes;
    private final int maxLines;

    public ImportSpeedLimits(
            SpeedLimitImportParser parser,
            RoadSegmentRepository segmentRepository,
            SpeedOverrideRepository overrideRepository,
            SpeedOverrideAudit audit,
            Clock clock,
            long maxFileSizeBytes,
            int maxLines) {
        this.parser = parser;
        this.segmentRepository = segmentRepository;
        this.overrideRepository = overrideRepository;
        this.audit = audit;
        this.clock = clock;
        this.maxFileSizeBytes = maxFileSizeBytes;
        this.maxLines = maxLines;
    }

    public ImportSpeedLimitsOutput execute(ImportSpeedLimitsInput input) {
        if (input.content().getBytes(StandardCharsets.UTF_8).length > maxFileSizeBytes) {
            throw new ImportFileTooLargeException(maxFileSizeBytes);
        }

        SpeedLimitImportParseResult parsed = parser.parse(input.content(), input.format());
        List<ImportRecord> records = new ArrayList<>();
        parsed.entries().stream()
                .map(entry -> new ImportRecord(entry.line(), entry, null))
                .forEach(records::add);
        parsed.errors().stream()
                .map(error -> new ImportRecord(error.line(), null, error.reason()))
                .forEach(records::add);
        records.sort(Comparator.comparingInt(ImportRecord::line));

        List<SpeedLimitImportIssue> errors = new ArrayList<>();
        int imported = 0;
        int processedLines = 0;
        for (ImportRecord record : records) {
            if (processedLines++ >= maxLines) {
                errors.add(new SpeedLimitImportIssue(record.line(), LINE_LIMIT_EXCEEDED));
                continue;
            }
            if (record.error() != null) {
                errors.add(new SpeedLimitImportIssue(record.line(), record.error()));
                continue;
            }

            SpeedLimitImportEntry entry = record.entry();
            RoadSegment segment = segmentRepository.findNearestWithin25Meters(
                    GeoPoint.of(entry.latitude(), entry.longitude())).orElse(null);
            if (segment == null) {
                errors.add(new SpeedLimitImportIssue(record.line(), NO_SEGMENT));
                continue;
            }

            RoadSpeedOverride existing = overrideRepository.findActiveBySegmentId(segment.id()).orElse(null);
            RoadSpeedOverride override;
            if (existing == null) {
                override = overrideRepository.save(new RoadSpeedOverride(
                        UUID.randomUUID(), segment.id(), entry.limitKmh(), true, entry.reason(),
                        input.authorId(), clock.instant()));
                audit.record("SPEED_LIMIT_OVERRIDE_IMPORTED", override.id(), input.authorId(),
                        Map.of("line", record.line(), "segmentId", segment.id().toString(),
                                "limitKmh", override.limitKmh()));
            } else {
                override = overrideRepository.save(new RoadSpeedOverride(
                        existing.id(), segment.id(), entry.limitKmh(), true, entry.reason(),
                        existing.createdBy(), existing.createdAt()));
                audit.record("SPEED_LIMIT_OVERRIDE_UPDATED_BY_IMPORT", override.id(), input.authorId(),
                        Map.of("line", record.line(), "segmentId", segment.id().toString(),
                                "limitKmh", override.limitKmh(), "previousLimitKmh", existing.limitKmh()));
            }
            imported++;
        }
        errors.sort(Comparator.comparingInt(SpeedLimitImportIssue::line));
        return new ImportSpeedLimitsOutput(imported, errors.size(), errors);
    }

    private record ImportRecord(int line, SpeedLimitImportEntry entry, String error) {
    }
}