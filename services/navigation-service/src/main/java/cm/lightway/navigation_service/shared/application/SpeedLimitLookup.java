package cm.lightway.navigation_service.shared.application;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.domain.enums.Coverage;
import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;

import java.util.List;

public interface SpeedLimitLookup {

    int MAX_BATCH = 500;

    Result lookup(List<GeoPoint> points);

    record Limit(Integer limitKmh, LimitSource source, Reliability reliability, String segmentId, String roadType) {
    }

    record Result(List<Limit> limits, Coverage coverage) {

        public Result {
            limits = List.copyOf(limits);
        }
    }

}
