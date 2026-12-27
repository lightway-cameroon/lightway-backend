package cm.lightway.navigation_service.roadnetwork.infrastructure.services;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class RoadSegmentSpatialIndexInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public RoadSegmentSpatialIndexInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_road_segment_geometry_gist "
                + "ON road_segment USING GIST (geometry)");
    }
}