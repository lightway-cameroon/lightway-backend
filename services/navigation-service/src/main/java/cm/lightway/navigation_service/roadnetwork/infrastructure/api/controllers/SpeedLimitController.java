package cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers;

import cm.lightway.navigation_service.roadnetwork.infrastructure.api.requests.SpeedLimitRequest;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses.SpeedLimitResponse;
import cm.lightway.navigation_service.shared.application.SpeedLimitLookup;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/navigation/speed-limits")
public class SpeedLimitController {

    private final SpeedLimitLookup speedLimitLookup;

    public SpeedLimitController(SpeedLimitLookup speedLimitLookup) {
        this.speedLimitLookup = speedLimitLookup;
    }

    @PostMapping
    public SpeedLimitResponse lookup(@Valid @RequestBody SpeedLimitRequest request) {
        List<GeoPoint> points = request.points().stream()
                .map(point -> new GeoPoint(point.latitude(), point.longitude(), point.headingDeg()))
                .toList();
        SpeedLimitLookup.Result result = speedLimitLookup.lookup(points);
        List<SpeedLimitResponse.Limit> limits = result.limits().stream()
                .map(limit -> new SpeedLimitResponse.Limit(
                        limit.limitKmh(), limit.source(), limit.reliability(), limit.segmentId(), limit.roadType()))
                .toList();
        return new SpeedLimitResponse(limits, result.coverage());
    }
}
