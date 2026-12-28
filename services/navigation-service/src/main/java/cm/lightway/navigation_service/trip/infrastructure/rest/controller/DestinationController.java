package cm.lightway.navigation_service.trip.infrastructure.rest.controller;

import cm.lightway.navigation_service.shared.infrastructure.CurrentUserAccessor;
import cm.lightway.navigation_service.trip.application.service.DestinationService;
import cm.lightway.navigation_service.trip.infrastructure.rest.dto.TripRequests;
import cm.lightway.navigation_service.trip.infrastructure.rest.dto.TripResponses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/navigation/destinations")
public class DestinationController {
    private final DestinationService destinations;
    private final CurrentUserAccessor currentUser;

    public DestinationController(DestinationService destinations,
                                 CurrentUserAccessor currentUser) {
        this.destinations = destinations;
        this.currentUser = currentUser;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<TripResponses.DestinationResponse> save(
            @RequestBody TripRequests.SaveDestinationRequest request) {
        UUID userId = currentUser.require().id();
        var destination = destinations.save(userId, request.label(), request.name(),
                request.address(), request.placeType(), request.latitude(), request.longitude());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TripResponses.DestinationResponse.from(destination));
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<TripResponses.DestinationResponse> list() {
        UUID userId = currentUser.require().id();
        return destinations.list(userId).stream()
                .map(TripResponses.DestinationResponse::from).toList();
    }

    @DeleteMapping("/{destinationId}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable UUID destinationId) {
        UUID userId = currentUser.require().id();
        destinations.delete(userId, destinationId);
        return ResponseEntity.noContent().build();
    }
}
