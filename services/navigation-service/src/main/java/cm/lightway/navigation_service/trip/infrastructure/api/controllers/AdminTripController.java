package cm.lightway.navigation_service.trip.infrastructure.api.controllers;

import cm.lightway.navigation_service.trip.application.usecases.queries.TripQueries;
import cm.lightway.navigation_service.trip.domain.enums.TripStatus;
import cm.lightway.navigation_service.trip.infrastructure.api.responses.TripResponses;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/navigation/trips")
public class AdminTripController {
    private final TripQueries trips;

    public AdminTripController(TripQueries trips) {
        this.trips = trips;
    }

    @GetMapping
    public AdminTripPage search(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) TripStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int pageNumber = Math.max(0, page);
        int pageSize = Math.min(Math.max(1, size), 100);
        var result = trips.searchForAdministration(userId, status, pageNumber, pageSize);
        return new AdminTripPage(result.content().stream()
                .map(TripResponses.TripResponse::from).toList(),
                result.page(), result.size(),
                result.totalElements(), result.totalPages());
    }

    @GetMapping("/{tripId}")
    public TripResponses.TripDetailResponse detail(@PathVariable UUID tripId) {
        var trip = trips.requireForAdministration(tripId);
        return new TripResponses.TripDetailResponse(
                TripResponses.TripResponse.from(trip), List.of(), null);
    }

    public record AdminTripPage(
            List<TripResponses.TripResponse> content,
            int page,
            int size,
            long totalElements,
            int totalPages) {
    }
}
