package cm.lightway.navigation_service.roadnetwork.infrastructure.configuration;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.EnsureZoneLoaded;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.ZoneLoading;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.createspeedlimitoverride.CreateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.deactivatespeedlimitoverride.DeactivateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.importspeedlimits.ImportSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatedefaultlimit.UpdateDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatespeedlimitoverride.UpdateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.getdefaultlimits.GetDefaultLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listspeedlimitoverrides.ListSpeedLimitOverrides;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit.ListSegmentsWithoutReliableLimit;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces.SearchPlaces;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments.SearchSegments;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitAudit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.PlaceRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.PlaceSearchSource;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadDataSource;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentSearchRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadZoneRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.UnreliableSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitResolver;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitImportParser;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideAudit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;
import cm.lightway.navigation_service.roadnetwork.infrastructure.services.zone.TransactionalZoneLoading;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.unit.DataSize;

import java.time.Clock;
import java.time.Duration;

@Configuration
public class RoadNetworkModuleConfiguration {

    @Bean
    Clock roadNetworkClock() {
        return Clock.systemUTC();
    }

    @Bean
    LookupSpeedLimits lookupSpeedLimits(SpeedLimitResolver resolver) {
        return new LookupSpeedLimits(resolver);
    }

    @Bean
    CreateSpeedLimitOverride createSpeedLimitOverride(
            SpeedOverrideRepository overrideRepository,
            RoadSegmentRepository segmentRepository,
            SpeedOverrideAudit audit,
            Clock clock) {
        return new CreateSpeedLimitOverride(overrideRepository, segmentRepository, audit, clock);
    }

    @Bean
    UpdateSpeedLimitOverride updateSpeedLimitOverride(
            SpeedOverrideRepository overrideRepository,
            RoadSegmentRepository segmentRepository,
            SpeedOverrideAudit audit) {
        return new UpdateSpeedLimitOverride(overrideRepository, segmentRepository, audit);
    }

    @Bean
    DeactivateSpeedLimitOverride deactivateSpeedLimitOverride(
            SpeedOverrideRepository overrideRepository,
            SpeedOverrideAudit audit) {
        return new DeactivateSpeedLimitOverride(overrideRepository, audit);
    }

    @Bean
    ListSpeedLimitOverrides listSpeedLimitOverrides(SpeedOverrideRepository overrideRepository) {
        return new ListSpeedLimitOverrides(overrideRepository);
    }

    @Bean
    ImportSpeedLimits importSpeedLimits(
            SpeedLimitImportParser parser,
            RoadSegmentRepository segmentRepository,
            SpeedOverrideRepository overrideRepository,
            SpeedOverrideAudit audit,
            Clock clock,
            @Value("${navigation.speed-limit-import.max-file-size:10MB}") DataSize maxFileSize,
            @Value("${navigation.speed-limit-import.max-lines:10000}") int maxLines) {
        return new ImportSpeedLimits(parser, segmentRepository, overrideRepository, audit,
                clock, maxFileSize.toBytes(), maxLines);
    }

    @Bean
    ListSegmentsWithoutReliableLimit listSegmentsWithoutReliableLimit(UnreliableSegmentRepository segmentRepository) {
        return new ListSegmentsWithoutReliableLimit(segmentRepository);
    }

    @Bean
    GetDefaultLimits getDefaultLimits(DefaultLimitRepository defaultLimitRepository) {
        return new GetDefaultLimits(defaultLimitRepository);
    }

    @Bean
    SearchPlaces searchPlaces(PlaceSearchSource searchSource, PlaceRepository placeRepository, Clock clock) {
        return new SearchPlaces(searchSource, placeRepository, clock);
    }

    @Bean
    SearchSegments searchSegments(
            RoadSegmentSearchRepository segmentSearchRepository,
            SpeedOverrideRepository speedOverrideRepository,
            ZoneLoading zoneLoading) {
        return new SearchSegments(segmentSearchRepository, speedOverrideRepository, zoneLoading);
    }

    @Bean
    UpdateDefaultLimit updateDefaultLimit(
            DefaultLimitRepository defaultLimitRepository,
            DefaultLimitAudit audit,
            Clock clock) {
        return new UpdateDefaultLimit(defaultLimitRepository, audit, clock);
    }

    @Bean
    ZoneLoading zoneLoading(
            RoadZoneRepository zoneRepository,
            RoadSegmentRepository segmentRepository,
            RoadDataSource roadDataSource,
            Clock clock,
            PlatformTransactionManager transactionManager,
            @Value("${navigation.zone.validity-days:30}") long validityDays) {
        EnsureZoneLoaded ensureZoneLoaded = new EnsureZoneLoaded(
                zoneRepository, segmentRepository, roadDataSource, clock, Duration.ofDays(validityDays));
        return new TransactionalZoneLoading(ensureZoneLoaded, new TransactionTemplate(transactionManager));
    }
}
