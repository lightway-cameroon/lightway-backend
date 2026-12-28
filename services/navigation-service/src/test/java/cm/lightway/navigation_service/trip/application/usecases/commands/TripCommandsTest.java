package cm.lightway.navigation_service.trip.application.usecases.commands;

import cm.lightway.navigation_service.trip.application.TripEndedPublisher;
import cm.lightway.navigation_service.trip.application.events.TripEnded;
import cm.lightway.navigation_service.trip.domain.entities.Trip;
import cm.lightway.navigation_service.trip.domain.repositories.TripPointRepository;
import cm.lightway.navigation_service.trip.domain.repositories.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TripCommandsTest {
    private TripRepository trips;
    private TripPointRepository points;
    private TripEndedPublisher events;
    private TripCommands service;

    @BeforeEach
    void setUp() {
        trips = mock(TripRepository.class);
        points = mock(TripPointRepository.class);
        events = mock(TripEndedPublisher.class);
        service = new TripCommands(trips, points, events);
    }

    @Test
    void createsTripWithRealStartedAtAndClientId() {
        UUID userId = UUID.randomUUID();
        UUID clientId = UUID.randomUUID();
        Instant startedAt = Instant.parse("2026-12-26T08:00:00Z");
        when(trips.findByClientTripIdAndUserId(clientId, userId)).thenReturn(Optional.empty());
        when(trips.save(any(Trip.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Trip trip = service.create(userId, clientId, startedAt);

        assertEquals(clientId, trip.getClientTripId());
        assertEquals(startedAt, trip.getStartedAt());
    }

    @Test
    void appendingTheSameSequenceReturnsDuplicates() {
        UUID userId = UUID.randomUUID();
        UUID tripId = UUID.randomUUID();
        Trip trip = new Trip(tripId, UUID.randomUUID(), userId,
                Instant.parse("2026-12-26T08:00:00Z"));
        when(trips.findByIdAndUserId(tripId, userId)).thenReturn(Optional.of(trip));
        when(points.existsByTripIdAndSeq(tripId, 1)).thenReturn(true);

        var result = service.append(userId, tripId, List.of(
                new TripCommands.PointInput(1, Instant.parse("2026-12-26T08:00:01Z"),
                        3.86, 11.51, 10.0, 8.0, 270.0, java.util.Map.of())));

        assertEquals(0, result.accepted());
        assertEquals(1, result.duplicates());
    }

    @Test
    void endUsesProvidedEndedAtAndPublishesEvent() {
        UUID userId = UUID.randomUUID();
        UUID tripId = UUID.randomUUID();
        Trip trip = new Trip(tripId, UUID.randomUUID(), userId,
                Instant.parse("2026-12-26T08:00:00Z"));
        Instant endedAt = Instant.parse("2026-12-26T08:18:00Z");
        when(trips.findByIdAndUserId(tripId, userId)).thenReturn(Optional.of(trip));
        when(trips.save(any(Trip.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Trip ended = service.end(userId, tripId, endedAt);

        assertEquals(endedAt, ended.getEndedAt());
        verify(events).publish(any(TripEnded.class));
    }
}
