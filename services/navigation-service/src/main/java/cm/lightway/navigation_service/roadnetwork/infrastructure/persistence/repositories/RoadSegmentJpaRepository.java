package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadSegmentModel;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface RoadSegmentJpaRepository extends JpaRepository<RoadSegmentModel, UUID> {

    List<RoadSegmentModel> findAllByZoneId(UUID zoneId);

    void deleteByZoneId(UUID zoneId);

    @Query("select segment from RoadSegmentModel segment "
            + "where segment.osmLimitKmh is null "
            + "and (:roadType is null or segment.roadType = :roadType) "
            + "and not exists (select override.id from RoadSpeedOverrideModel override "
            + "where override.segmentId = segment.id and override.active = true) "
            + "order by segment.roadType, segment.id")
    List<RoadSegmentModel> findWithoutReliableLimit(@Param("roadType") RoadType roadType, Pageable pageable);

    @Query("select count(segment) from RoadSegmentModel segment "
            + "where segment.osmLimitKmh is null "
            + "and (:roadType is null or segment.roadType = :roadType) "
            + "and not exists (select override.id from RoadSpeedOverrideModel override "
            + "where override.segmentId = segment.id and override.active = true)")
    long countWithoutReliableLimit(@Param("roadType") RoadType roadType);

    @Query(value = """
            SELECT segment.*
            FROM road_segment segment
            WHERE segment.name IS NOT NULL
              AND translate(lower(segment.name), 'àáâãäåæçèéêëìíîïñòóôõöøùúûüýÿ',
                            'aaaaaaa' || 'c' || 'eeee' || 'iiii' || 'n' || 'oooooo' || 'uuuu' || 'yy')
                  LIKE CONCAT('%', :normalizedName, '%')
              AND (CAST(:roadType AS varchar) IS NULL OR segment.road_type = CAST(:roadType AS varchar))
            ORDER BY translate(lower(segment.name), 'àáâãäåæçèéêëìíîïñòóôõöøùúûüýÿ',
                                'aaaaaaa' || 'c' || 'eeee' || 'iiii' || 'n' || 'oooooo' || 'uuuu' || 'yy'),
                     segment.id
            """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM road_segment segment
                    WHERE segment.name IS NOT NULL
                      AND translate(lower(segment.name), 'àáâãäåæçèéêëìíîïñòóôõöøùúûüýÿ',
                                    'aaaaaaa' || 'c' || 'eeee' || 'iiii' || 'n' || 'oooooo' || 'uuuu' || 'yy')
                          LIKE CONCAT('%', :normalizedName, '%')
                      AND (CAST(:roadType AS varchar) IS NULL OR segment.road_type = CAST(:roadType AS varchar))
                    """,
            nativeQuery = true)
    Page<RoadSegmentModel> searchByName(
            @Param("normalizedName") String normalizedName,
            @Param("roadType") String roadType,
            Pageable pageable);

    @Query(value = """
            WITH query_point AS (
                SELECT ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326) AS geometry
            ), candidates AS (
                SELECT segment.*,
                       ST_Distance(segment.geometry::geography, query_point.geometry::geography) AS distance_m,
                       ST_LineLocatePoint(segment.geometry, query_point.geometry) AS line_fraction,
                       ST_Length(segment.geometry::geography) AS length_m
                FROM road_segment segment
                CROSS JOIN query_point
                WHERE segment.geometry && ST_Expand(
                          query_point.geometry,
                          25.0 / 111320.0,
                          25.0 / (111320.0 * GREATEST(0.01, COS(RADIANS(:latitude))))
                      )
                  AND ST_DWithin(segment.geometry::geography, query_point.geometry::geography, 25)
            ), directed_candidates AS (
                SELECT candidates.*,
                       ST_Azimuth(
                           ST_LineInterpolatePoint(
                               geometry,
                               GREATEST(0.0, line_fraction - 2.0 / NULLIF(length_m, 0.0))
                           )::geography,
                           ST_LineInterpolatePoint(
                               geometry,
                               LEAST(1.0, line_fraction + 2.0 / NULLIF(length_m, 0.0))
                           )::geography
                       ) AS line_bearing
                FROM candidates
            )
            SELECT id, distance_m AS "distanceM"
            FROM directed_candidates
            WHERE CAST(:headingDeg AS double precision) IS NULL
               OR (
                    line_bearing IS NOT NULL
                    AND (
                        ABS(DEGREES(ATAN2(
                            SIN(RADIANS(DEGREES(line_bearing) - CAST(:headingDeg AS double precision))),
                            COS(RADIANS(DEGREES(line_bearing) - CAST(:headingDeg AS double precision)))
                        ))) <= 45.0
                        OR (
                            one_way = false
                            AND ABS(DEGREES(ATAN2(
                                SIN(RADIANS(DEGREES(line_bearing) + 180.0 - CAST(:headingDeg AS double precision))),
                                COS(RADIANS(DEGREES(line_bearing) + 180.0 - CAST(:headingDeg AS double precision)))
                            ))) <= 45.0
                        )
                    )
               )
            ORDER BY distance_m
            LIMIT :limit
            """, nativeQuery = true)
    List<NearbyRoadSegmentProjection> findNearbyWithin25Meters(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("headingDeg") Double headingDeg,
            @Param("limit") int limit);
}