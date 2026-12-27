package cm.lightway.navigation_service.roadnetwork.domain.entities;

import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;

public record SpeedLimit(Integer limitKmh, LimitSource source, Reliability reliability, String segmentId, String roadType) {

    public static SpeedLimit unknown() {
        return new SpeedLimit(null, LimitSource.INCONNUE, Reliability.AUCUNE, null, null);
    }
}
