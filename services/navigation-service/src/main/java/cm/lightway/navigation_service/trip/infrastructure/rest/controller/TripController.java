package cm.lightway.navigation_service.trip.infrastructure.rest.controller;

import cm.lightway.navigation_service.shared.infrastructure.CurrentUserAccessor;
import cm.lightway.navigation_service.trip.application.service.TripService;
import cm.lightway.navigation_service.trip.domain.repositories.TripPointRepository;
import cm.lightway.navigation_service.trip.domain.repositories.TripRepository;
import cm.lightway.navigation_service.trip.infrastructure.rest.dto.TripRequests;
import cm.lightway.navigation_service.trip.infrastructure.rest.dto.TripResponses;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/navigation/trips")
public class TripController {
    private final TripService tripService;
    private final TripRepository trips;
    private final TripPointRepository points;
    private final CurrentUserAccessor currentUser;

    public TripController(TripService tripService, TripRepository trips,
                          TripPointRepository points, CurrentUserAccessor currentUser) {
        this.tripService = tripService;
        this.trips = trips;
        this.points = points;
        this.currentUser = currentUser;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<TripResponses.TripResponse> create(
            @RequestBody(required = false) TripRequests.CreateTripRequest request) {
        UUID userId = currentUser.require().id();
        var trip = tripService.create(userId,
                request == null ? null : request.clientTripId(),
                request == null ? null : request.startedAt());
        return ResponseEntity.status(HttpStatus.CREATED).body(TripResponses.TripResponse.from(trip));
    }

    @PostMapping("/{tripId}/points")
    @Transactional
    public TripResponses.PointBatchResponse addPoints(
            @PathVariable UUID tripId,
            @RequestBody TripRequests.AddPointsRequest request) {
        UUID userId = currentUser.require().id();
        var inputs = request.points().stream()
                .map(point -> new TripService.PointInput(point.seq(), point.recordedAt(),
                        point.latitude(), point.longitude(), point.speedKmh(), point.accuracyM(),
                        point.headingDeg(), point.extras()))
                .toList();
        var result = tripService.append(userId, tripId, inputs);
        return new TripResponses.PointBatchResponse(
                result.accepted(), result.duplicates(), result.rejected());
    }

    @PostMapping("/{tripId}/end")
    @Transactional
    public TripResponses.EndResponse end(@PathVariable UUID tripId,
                                         @RequestBody(required = false) TripRequests.EndTripRequest request) {
        UUID userId = currentUser.require().id();
        var trip = tripService.end(userId, tripId, request == null ? null : request.endedAt());
        return new TripResponses.EndResponse(trip.getStatus().name());
    }

    @PostMapping("/{tripId}/cancel")
    @Transactional
    public TripResponses.TripResponse cancel(@PathVariable UUID tripId) {
        UUID userId = currentUser.require().id();
        return TripResponses.TripResponse.from(tripService.cancel(userId, tripId));
    }

    @GetMapping
    @Transactional(readOnly = true)
    public java.util.List<TripResponses.TripResponse> history() {
        UUID userId = currentUser.require().id();
        return trips.findByUserIdOrderByStartedAtDesc(userId).stream()
                .map(TripResponses.TripResponse::from).toList();
    }

    @GetMapping("/{tripId}")
    @Transactional(readOnly = true)
    public TripResponses.TripDetailResponse detail(@PathVariable UUID tripId) {
        UUID userId = currentUser.require().id();
        var trip = tripService.requireOwned(userId, tripId);
        return new TripResponses.TripDetailResponse(
                TripResponses.TripResponse.from(trip), java.util.List.of(), null);
    }

    @GetMapping("/{tripId}/points")
    @Transactional(readOnly = true)
    public java.util.List<TripResponses.TripPointResponse> pointPage(
            @PathVariable UUID tripId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "1000") int size) {
        UUID userId = currentUser.require().id();
        tripService.requireOwned(userId, tripId);
        int pageSize = Math.min(Math.max(size, 1), 1000);
        return points.findByTripIdOrderBySeqAsc(
                        tripId, PageRequest.of(Math.max(page, 0), pageSize))
                .stream().map(TripResponses.TripPointResponse::from).toList();
    }
}
