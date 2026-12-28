package cm.lightway.navigation_service.trip.infrastructure.rest.dto;

import cm.lightway.navigation_service.trip.domain.entities.SavedDestination;
import cm.lightway.navigation_service.trip.domain.entities.Trip;
import cm.lightway.navigation_service.trip.domain.entities.TripPoint;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TripResponses {
    private TripResponses() {
    }

    public record TripResponse(UUID tripId, UUID clientTripId, String status, Instant startedAt,
                               Instant endedAt, int pointCount) {
        public static TripResponse from(Trip trip) {
            return new TripResponse(trip.getId(), trip.getClientTripId(), trip.getStatus().name(),
                    trip.getStartedAt(), trip.getEndedAt(), trip.getPointCount());
        }
    }

    public record PointBatchResponse(int accepted, int duplicates, int rejected) {
    }

    public record EndResponse(String status) {
    }

    public record TripPointResponse(int seq, Instant recordedAt, double latitude, double longitude,
                                    Double speedKmh, Double accuracyM, Double headingDeg,
                                    Map<String, Double> extras) {
        public static TripPointResponse from(TripPoint point) {
            return new TripPointResponse(point.getSeq(), point.getRecordedAt(), point.getLatitude(),
                    point.getLongitude(), point.getSpeedKmh(), point.getAccuracyM(),
                    point.getHeadingDeg(), point.getExtras());
        }
    }

    public record DestinationResponse(UUID destinationId, String label, String name, String address,
                                      String placeType, double latitude, double longitude,
                                      Instant addedAt) {
        public static DestinationResponse from(SavedDestination destination) {
            return new DestinationResponse(destination.getId(), destination.getLabel(),
                    destination.getName(), destination.getAddress(), destination.getPlaceType(),
                    destination.getLatitude(), destination.getLongitude(), destination.getAddedAt());
        }
    }

    public record TripDetailResponse(TripResponse trip, List<Object> facts, Double averageScore) {
    }
}
