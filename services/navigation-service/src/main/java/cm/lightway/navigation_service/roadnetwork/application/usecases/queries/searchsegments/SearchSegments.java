package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.EnsureZoneLoadedInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.ZoneLoading;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegmentMatch;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegmentSearchPage;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidSegmentSearchRequestException;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidSearchTextException;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ZoneRefreshFailedException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentSearchRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

public final class SearchSegments {

    private static final int MAX_POINT_RESULTS = 5;

    private final RoadSegmentSearchRepository segmentSearchRepository;
    private final SpeedOverrideRepository speedOverrideRepository;
    private final ZoneLoading zoneLoading;

    public SearchSegments(
            RoadSegmentSearchRepository segmentSearchRepository,
            SpeedOverrideRepository speedOverrideRepository,
            ZoneLoading zoneLoading) {
        this.segmentSearchRepository = segmentSearchRepository;
        this.speedOverrideRepository = speedOverrideRepository;
        this.zoneLoading = zoneLoading;
    }

    public SearchSegmentsOutput execute(SearchSegmentsInput input) {
        boolean latitudeProvided = input.latitude() != null;
        boolean longitudeProvided = input.longitude() != null;
        boolean nameProvided = input.name() != null && !input.name().isBlank();
        if (latitudeProvided != longitudeProvided) {
            throw invalidRequest("La latitude et la longitude doivent être fournies ensemble");
        }

        boolean pointMode = latitudeProvided;
        if (pointMode == nameProvided) {
            throw invalidRequest("Fournissez soit un point, soit un nom de tronçon");
        }

        if (pointMode) {
            return searchNearPoint(input);
        }
        return searchByName(input);
    }

    private SearchSegmentsOutput searchNearPoint(SearchSegmentsInput input) {
        GeoPoint point = GeoPoint.of(input.latitude(), input.longitude());
        boolean available = true;
        try {
            zoneLoading.execute(new EnsureZoneLoadedInput(point));
        } catch (ZoneRefreshFailedException exception) {
            available = false;
        }

        List<RoadSegmentMatch> matches = segmentSearchRepository.findNearestWithin25Meters(point, MAX_POINT_RESULTS);
        List<SearchSegmentsOutput.SearchSegment> results = matches.stream()
                .map(match -> toResult(match.segment(), match.distanceM()))
                .toList();
        return new SearchSegmentsOutput(results, results.size(), 0, MAX_POINT_RESULTS, available);
    }

    private SearchSegmentsOutput searchByName(SearchSegmentsInput input) {
        String name = input.name().trim();
        if (name.length() < 3) {
            throw new InvalidSearchTextException("Le nom doit contenir au moins 3 caractères");
        }
        if (input.page() < 0 || input.size() < 1 || input.size() > 100) {
            throw invalidRequest("La pagination doit utiliser une page positive et une taille entre 1 et 100");
        }

        RoadSegmentSearchPage result = segmentSearchRepository.searchByName(
                normalize(name), input.roadType(), input.page(), input.size());
        List<SearchSegmentsOutput.SearchSegment> segments = result.segments().stream()
                .map(segment -> toResult(segment, null))
                .toList();
        return new SearchSegmentsOutput(segments, result.totalElements(), input.page(), input.size(), true);
    }

    private SearchSegmentsOutput.SearchSegment toResult(RoadSegment segment, Double distanceM) {
        Integer activeOverrideKmh = speedOverrideRepository.findActiveBySegmentId(segment.id())
                .map(RoadSpeedOverride::limitKmh)
                .orElse(null);
        return new SearchSegmentsOutput.SearchSegment(segment, activeOverrideKmh, distanceM);
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);
    }

    private static InvalidSegmentSearchRequestException invalidRequest(String message) {
        return new InvalidSegmentSearchRequestException(message);
    }
}