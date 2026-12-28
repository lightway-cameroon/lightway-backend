package cm.lightway.navigation_service.trip.infrastructure.api.controllers;

import cm.lightway.navigation_service.shared.infrastructure.CurrentUserAccessor;
import cm.lightway.navigation_service.trip.application.usecases.commands.DestinationCommands;
import cm.lightway.navigation_service.trip.application.usecases.queries.DestinationQueries;
import cm.lightway.navigation_service.trip.infrastructure.api.requests.TripRequests;
import cm.lightway.navigation_service.trip.infrastructure.api.responses.TripResponses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    private final DestinationCommands destinationCommands;
    private final DestinationQueries destinationQueries;
    private final CurrentUserAccessor currentUser;

    public DestinationController(DestinationCommands destinationCommands,
                                 DestinationQueries destinationQueries,
                                 CurrentUserAccessor currentUser) {
        this.destinationCommands = destinationCommands;
        this.destinationQueries = destinationQueries;
        this.currentUser = currentUser;
    }

    @PostMapping
    public ResponseEntity<TripResponses.DestinationResponse> save(
            @RequestBody TripRequests.SaveDestinationRequest request) {
        UUID userId = currentUser.require().id();
        var destination = destinationCommands.save(userId, request.label(), request.name(),
                request.address(), request.placeType(), request.latitude(), request.longitude());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TripResponses.DestinationResponse.from(destination));
    }

    @GetMapping
    public List<TripResponses.DestinationResponse> list() {
        UUID userId = currentUser.require().id();
        return destinationQueries.list(userId).stream()
                .map(TripResponses.DestinationResponse::from).toList();
    }

    @DeleteMapping("/{destinationId}")
    public ResponseEntity<Void> delete(@PathVariable UUID destinationId) {
        UUID userId = currentUser.require().id();
        destinationCommands.delete(userId, destinationId);
        return ResponseEntity.noContent().build();
    }
}
