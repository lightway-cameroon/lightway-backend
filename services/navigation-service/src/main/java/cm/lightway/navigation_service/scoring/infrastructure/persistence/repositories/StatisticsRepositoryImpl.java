package cm.lightway.navigation_service.scoring.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.scoring.domain.entities.ScoreDistribution;
import cm.lightway.navigation_service.scoring.domain.entities.SpeedingStatsBySegment;
import cm.lightway.navigation_service.scoring.domain.entities.SpeedingStatsByTimeSlot;
import cm.lightway.navigation_service.scoring.domain.repositories.StatisticsRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class StatisticsRepositoryImpl implements StatisticsRepository {

    private final JdbcTemplate jdbc;

    public StatisticsRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public ScoreDistribution getScoreDistribution(Instant from, Instant to, UUID rulesVersionId) {
        String sql = """
                SELECT 
                    COUNT(*) as total,
                    AVG(global_score) as average,
                    COUNT(CASE WHEN global_score >= 0 AND global_score <= 20 THEN 1 END) as range_0_20,
                    COUNT(CASE WHEN global_score > 20 AND global_score <= 40 THEN 1 END) as range_21_40,
                    COUNT(CASE WHEN global_score > 40 AND global_score <= 60 THEN 1 END) as range_41_60,
                    COUNT(CASE WHEN global_score > 60 AND global_score <= 80 THEN 1 END) as range_61_80,
                    COUNT(CASE WHEN global_score > 80 AND global_score <= 100 THEN 1 END) as range_81_100
                FROM scoring_evaluation
                WHERE computed_at >= ? AND computed_at <= ?
                AND status = 'CALCULE'
                AND global_score IS NOT NULL
                """ + (rulesVersionId != null ? "AND rules_version_id = ?" : "");

        return jdbc.queryForObject(sql, (rs, rowNum) -> {
            Map<String, Long> ranges = new LinkedHashMap<>();
            ranges.put(ScoreDistribution.RANGE_0_20, rs.getLong("range_0_20"));
            ranges.put(ScoreDistribution.RANGE_21_40, rs.getLong("range_21_40"));
            ranges.put(ScoreDistribution.RANGE_41_60, rs.getLong("range_41_60"));
            ranges.put(ScoreDistribution.RANGE_61_80, rs.getLong("range_61_80"));
            ranges.put(ScoreDistribution.RANGE_81_100, rs.getLong("range_81_100"));

            return new ScoreDistribution(
                    rs.getLong("total"),
                    rs.getDouble("average"),
                    ranges
            );
        }, rulesVersionId != null 
                ? new Object[]{from, to, rulesVersionId} 
                : new Object[]{from, to});
    }

    @Override
    public List<SpeedingStatsBySegment> getSpeedingStatsBySegment(Instant from, Instant to, int limit) {
        String sql = """
                SELECT 
                    segment_id,
                    segment_name,
                    COUNT(*) as total_events,
                    AVG(excess_kmh) as avg_excess,
                    MAX(excess_kmh) as max_excess,
                    COUNT(DISTINCT e.trip_id) as affected_trips
                FROM scoring_event ev
                JOIN scoring_evaluation e ON ev.evaluation_id = e.id
                JOIN (
                    SELECT 
                        ev.id,
                        CAST(ev.details->>'segmentId' AS uuid) as segment_id,
                        ev.details->>'segmentName' as segment_name,
                        CAST(ev.amplitude AS double precision) as excess_kmh
                    FROM scoring_event ev
                    WHERE ev.event_type = 'SPEEDING'
                    AND ev.details IS NOT NULL
                    AND ev.details->>'segmentId' IS NOT NULL
                ) segment_data ON ev.id = segment_data.id
                WHERE e.computed_at >= ? AND e.computed_at <= ?
                GROUP BY segment_id, segment_name
                ORDER BY total_events DESC
                LIMIT ?
                """;

        return jdbc.query(sql, (rs, rowNum) -> new SpeedingStatsBySegment(
                UUID.fromString(rs.getString("segment_id")),
                rs.getString("segment_name"),
                rs.getLong("total_events"),
                rs.getDouble("avg_excess"),
                rs.getDouble("max_excess"),
                rs.getLong("affected_trips")
        ), from, to, limit);
    }

    @Override
    public List<SpeedingStatsByTimeSlot> getSpeedingStatsByTimeSlot(Instant from, Instant to) {
        String sql = """
                WITH time_slots AS (
                    SELECT 
                        e.trip_id,
                        e.computed_at,
                        CASE 
                            WHEN EXTRACT(HOUR FROM e.computed_at AT TIME ZONE 'UTC') >= 0 
                                AND EXTRACT(HOUR FROM e.computed_at AT TIME ZONE 'UTC') < 6 THEN '00h-06h'
                            WHEN EXTRACT(HOUR FROM e.computed_at AT TIME ZONE 'UTC') >= 6 
                                AND EXTRACT(HOUR FROM e.computed_at AT TIME ZONE 'UTC') < 12 THEN '06h-12h'
                            WHEN EXTRACT(HOUR FROM e.computed_at AT TIME ZONE 'UTC') >= 12 
                                AND EXTRACT(HOUR FROM e.computed_at AT TIME ZONE 'UTC') < 18 THEN '12h-18h'
                            ELSE '18h-24h'
                        END as time_slot,
                        (SELECT COUNT(*) FROM scoring_event ev 
                         WHERE ev.evaluation_id = e.id 
                         AND ev.event_type = 'SPEEDING') as speeding_count
                    FROM scoring_evaluation e
                    WHERE e.computed_at >= ? AND e.computed_at <= ?
                    AND e.status = 'CALCULE'
                )
                SELECT 
                    time_slot,
                    SUM(speeding_count) as total_speeding,
                    COUNT(DISTINCT trip_id) as total_trips,
                    CASE 
                        WHEN COUNT(DISTINCT trip_id) > 0 
                        THEN CAST(SUM(speeding_count) AS double precision) / COUNT(DISTINCT trip_id)
                        ELSE 0 
                    END as speeding_rate
                FROM time_slots
                GROUP BY time_slot
                ORDER BY time_slot
                """;

        return jdbc.query(sql, (rs, rowNum) -> new SpeedingStatsByTimeSlot(
                rs.getString("time_slot"),
                rs.getLong("total_speeding"),
                rs.getLong("total_trips"),
                rs.getDouble("speeding_rate")
        ), from, to);
    }
}
