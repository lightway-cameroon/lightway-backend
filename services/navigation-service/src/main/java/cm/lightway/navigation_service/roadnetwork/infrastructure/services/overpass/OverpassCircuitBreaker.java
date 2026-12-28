package cm.lightway.navigation_service.roadnetwork.infrastructure.services.overpass;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

final class OverpassCircuitBreaker {

    private static final int FAILURE_THRESHOLD = 5;
    private static final Duration OPEN_DURATION = Duration.ofMinutes(5);

    private final Clock clock;
    private int consecutiveFailures;
    private Instant openUntil;

    OverpassCircuitBreaker(Clock clock) {
        this.clock = clock;
    }

    synchronized boolean isCallPermitted() {
        if (openUntil == null) {
            return true;
        }
        if (clock.instant().isBefore(openUntil)) {
            return false;
        }

        consecutiveFailures = 0;
        openUntil = null;
        return true;
    }

    synchronized void recordFailure() {
        consecutiveFailures++;
        if (consecutiveFailures >= FAILURE_THRESHOLD) {
            openUntil = clock.instant().plus(OPEN_DURATION);
        }
    }

    synchronized void recordSuccess() {
        consecutiveFailures = 0;
        openUntil = null;
    }
}