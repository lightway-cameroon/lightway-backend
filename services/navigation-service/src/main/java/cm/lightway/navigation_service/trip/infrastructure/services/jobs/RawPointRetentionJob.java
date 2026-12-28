package cm.lightway.navigation_service.trip.infrastructure.services.jobs;

import cm.lightway.navigation_service.trip.domain.repositories.TripPointRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class RawPointRetentionJob {
    private final TripPointRepository points;
    private final int rawPointDays;

    public RawPointRetentionJob(TripPointRepository points,
                                @Value("${navigation.retention.raw-point-days:30}") int rawPointDays) {
        this.points = points;
        this.rawPointDays = rawPointDays;
    }

    @Scheduled(cron = "${navigation.retention.purge-cron:0 0 3 * * *}")
    @Transactional
    public long purgeExpiredPoints() {
        if (rawPointDays <= 0) {
            return 0;
        }
        return points.deleteByRecordedAtBefore(
                Instant.now().minus(rawPointDays, ChronoUnit.DAYS));
    }
}
