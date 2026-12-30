package cm.lightway.navigation_service.roadnetwork.domain.entities;

public record SpeedLimitImportEntry(int line, double latitude, double longitude, int limitKmh, String reason) {
}