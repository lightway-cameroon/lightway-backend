package cm.lightway.navigation_service.roadnetwork.infrastructure.services.overpass;

final class OverpassRequestFailedException extends RuntimeException {

    OverpassRequestFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}