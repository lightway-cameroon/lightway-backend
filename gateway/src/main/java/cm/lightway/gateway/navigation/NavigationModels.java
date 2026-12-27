package cm.lightway.gateway.navigation;

import java.util.List;

public final class NavigationModels {
    private NavigationModels() {}

    public enum TripStatus {
        EN_COURS,
        TERMINE,
        ANNULE,
        INTERROMPU
    }

    public record Trip(
        String tripId,
        String clientTripId,
        TripStatus status,
        String startedAt,
        String endedAt,
        int pointCount,
        double distanceM,
        long durationS) {}

    public record TripPage(
        List<Trip> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {}

    public record TripDetailRest(Trip trip, List<Object> facts, Double averageScore) {}

    public record TripDetail(Trip trip, List<Object> facts, Double averageScore) {}

    public record PointInput(
        int seq,
        String recordedAt,
        double latitude,
        double longitude,
        Double speedKmh,
        Double accuracyM,
        Double headingDeg,
        List<MeasurementInput> extras) {}

    public record MeasurementInput(String name, double value) {}

    public record PointRest(
        int seq,
        String recordedAt,
        double latitude,
        double longitude,
        Double speedKmh,
        Double accuracyM,
        Double headingDeg,
        java.util.Map<String, Double> extras) {}

    public record TripPoint(
        int seq,
        String recordedAt,
        double latitude,
        double longitude,
        Double speedKmh,
        Double accuracyM,
        Double headingDeg,
        List<MeasurementInput> extras) {
        public static TripPoint from(PointRest point) {
            List<MeasurementInput> extras = point.extras() == null
                ? List.of()
                : point.extras().entrySet().stream()
                    .sorted(java.util.Map.Entry.comparingByKey())
                    .map(entry -> new MeasurementInput(entry.getKey(), entry.getValue()))
                    .toList();
            return new TripPoint(point.seq(), point.recordedAt(), point.latitude(), point.longitude(),
                point.speedKmh(), point.accuracyM(), point.headingDeg(), extras);
        }
    }

    public record AddPointsRequest(List<PointInput> points) {}

    public record AddPointsResponse(int accepted, int duplicates, int rejected) {}

    public record EndTripRequest(String endedAt) {}

    public record EndTripResponse(TripStatus status) {}

    public record DestinationInput(
        String label,
        String name,
        String address,
        String placeType,
        Double latitude,
        Double longitude) {}

    public record Destination(
        String destinationId,
        String label,
        String name,
        String address,
        String placeType,
        double latitude,
        double longitude,
        String addedAt) {}

    public record CreateTripRequest(String clientTripId, String startedAt) {}

    public record TripPointRequest(
        int seq,
        String recordedAt,
        double latitude,
        double longitude,
        Double speedKmh,
        Double accuracyM,
        Double headingDeg,
        java.util.Map<String, Double> extras) {}

    public record AddTripPointsRequest(List<TripPointRequest> points) {}

    public record SaveDestinationRequest(
        String label,
        String name,
        String address,
        String placeType,
        Double latitude,
        Double longitude) {}
}
