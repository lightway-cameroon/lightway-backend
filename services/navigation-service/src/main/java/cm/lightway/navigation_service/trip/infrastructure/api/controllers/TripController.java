package cm.lightway.navigation_service.trip.infrastructure.api.controllers;

import cm.lightway.navigation_service.shared.infrastructure.CurrentUserAccessor;
import cm.lightway.navigation_service.trip.application.usecases.commands.TripCommands;
import cm.lightway.navigation_service.trip.application.usecases.queries.TripQueries;
import cm.lightway.navigation_service.trip.infrastructure.api.requests.TripRequests;
import cm.lightway.navigation_service.trip.infrastructure.api.responses.TripResponses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/navigation/trips")
public class TripController {
    private final TripCommands tripCommands;
    private final TripQueries tripQueries;
    private final CurrentUserAccessor currentUser;

    public TripController(TripCommands tripCommands, TripQueries tripQueries,
                          CurrentUserAccessor currentUser) {
        this.tripCommands = tripCommands;
        this.tripQueries = tripQueries;
        this.currentUser = currentUser;
    }

    @PostMapping
    public ResponseEntity<TripResponses.TripResponse> create(
            @RequestBody(required = false) TripRequests.CreateTripRequest request) {
        UUID userId = currentUser.require().id();
        var trip = tripCommands.create(userId,
                request == null ? null : request.clientTripId(),
                request == null ? null : request.startedAt());
        return ResponseEntity.status(HttpStatus.CREATED).body(TripResponses.TripResponse.from(trip));
    }

    @PostMapping("/{tripId}/points")
    public TripResponses.PointBatchResponse addPoints(
            @PathVariable UUID tripId,
            @RequestBody TripRequests.AddPointsRequest request) {
        UUID userId = currentUser.require().id();
        var inputs = request.points().stream()
                .map(point -> new TripCommands.PointInput(point.seq(), point.recordedAt(),
                        point.latitude(), point.longitude(), point.speedKmh(), point.accuracyM(),
                        point.headingDeg(), point.extras()))
                .toList();
        var result = tripCommands.append(userId, tripId, inputs);
        return new TripResponses.PointBatchResponse(
                result.accepted(), result.duplicates(), result.rejected());
    }

    @PostMapping("/{tripId}/end")
    public TripResponses.EndResponse end(@PathVariable UUID tripId,
                                         @RequestBody(required = false) TripRequests.EndTripRequest request) {
        UUID userId = currentUser.require().id();
        var trip = tripCommands.end(userId, tripId, request == null ? null : request.endedAt());
        return new TripResponses.EndResponse(trip.getStatus().name());
    }

    @PostMapping("/{tripId}/cancel")
    public TripResponses.TripResponse cancel(@PathVariable UUID tripId) {
        UUID userId = currentUser.require().id();
        return TripResponses.TripResponse.from(tripCommands.cancel(userId, tripId));
    }

    @GetMapping
    public List<TripResponses.TripResponse> history() {
        UUID userId = currentUser.require().id();
        return tripQueries.history(userId).stream()
                .map(TripResponses.TripResponse::from).toList();
    }

    @GetMapping("/{tripId}")
    public TripResponses.TripDetailResponse detail(@PathVariable UUID tripId) {
        UUID userId = currentUser.require().id();
        var trip = tripQueries.requireOwned(userId, tripId);
        return new TripResponses.TripDetailResponse(
                TripResponses.TripResponse.from(trip), java.util.List.of(), null);
    }

    @GetMapping("/{tripId}/points")
    public List<TripResponses.TripPointResponse> pointPage(
            @PathVariable UUID tripId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "1000") int size) {
        UUID userId = currentUser.require().id();
        int pageSize = Math.min(Math.max(size, 1), 1000);
        return tripQueries.points(userId, tripId, page, pageSize)
                .stream().map(TripResponses.TripPointResponse::from).toList();
    }
}
