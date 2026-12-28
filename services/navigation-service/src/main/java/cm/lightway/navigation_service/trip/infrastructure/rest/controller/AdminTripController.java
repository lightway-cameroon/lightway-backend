package cm.lightway.navigation_service.trip.infrastructure.rest.controller;

import cm.lightway.navigation_service.trip.domain.entities.Trip;
import cm.lightway.navigation_service.trip.domain.enums.TripStatus;
import cm.lightway.navigation_service.trip.domain.exceptions.TripNotFoundException;
import cm.lightway.navigation_service.trip.domain.repositories.TripRepository;
import cm.lightway.navigation_service.trip.infrastructure.rest.dto.TripResponses;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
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
    private final TripRepository trips;

    public AdminTripController(TripRepository trips) {
        this.trips = trips;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public AdminTripPage search(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) TripStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int pageNumber = Math.max(0, page);
        int pageSize = Math.min(Math.max(1, size), 100);
        var result = trips.searchForAdministration(
                userId, status, PageRequest.of(pageNumber, pageSize));
        return new AdminTripPage(result.getContent().stream()
                .map(TripResponses.TripResponse::from).toList(),
                result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @GetMapping("/{tripId}")
    @Transactional(readOnly = true)
    public TripResponses.TripDetailResponse detail(@PathVariable UUID tripId) {
        Trip trip = trips.findById(tripId).orElseThrow(TripNotFoundException::new);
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
