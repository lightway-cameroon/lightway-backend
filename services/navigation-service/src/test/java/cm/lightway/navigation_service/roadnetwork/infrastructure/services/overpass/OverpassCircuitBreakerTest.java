package cm.lightway.navigation_service.roadnetwork.infrastructure.services.overpass;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverpassCircuitBreakerTest {

    @Test
    void blocksAfterFiveFailuresUntilFiveMinutesHaveElapsed() {
        AdjustableClock clock = new AdjustableClock(Clock.fixed(
                Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));
        OverpassCircuitBreaker circuitBreaker = new OverpassCircuitBreaker(clock);

        for (int failure = 0; failure < 5; failure++) {
            circuitBreaker.recordFailure();
        }
        assertFalse(circuitBreaker.isCallPermitted());

        clock.advance(Duration.ofMinutes(4).plusSeconds(59));
        assertFalse(circuitBreaker.isCallPermitted());

        clock.advance(Duration.ofSeconds(1));
        assertTrue(circuitBreaker.isCallPermitted());
    }

    @Test
    void successResetsTheConsecutiveFailureCount() {
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        OverpassCircuitBreaker circuitBreaker = new OverpassCircuitBreaker(clock);

        for (int failure = 0; failure < 4; failure++) {
            circuitBreaker.recordFailure();
        }
        circuitBreaker.recordSuccess();
        for (int failure = 0; failure < 4; failure++) {
            circuitBreaker.recordFailure();
        }

        assertTrue(circuitBreaker.isCallPermitted());
    }

    private static final class AdjustableClock extends Clock {

        private Clock clock;

        private AdjustableClock(Clock clock) {
            this.clock = clock;
        }

        private void advance(Duration duration) {
            clock = Clock.offset(clock, duration);
        }

        @Override
        public ZoneId getZone() {
            return clock.getZone();
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new AdjustableClock(clock.withZone(zone));
        }

        @Override
        public Instant instant() {
            return clock.instant();
        }
    }
}