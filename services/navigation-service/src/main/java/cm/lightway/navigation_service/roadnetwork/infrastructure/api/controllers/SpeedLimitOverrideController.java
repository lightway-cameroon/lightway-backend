package cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.createspeedlimitoverride.CreateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.createspeedlimitoverride.CreateSpeedLimitOverrideInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.deactivatespeedlimitoverride.DeactivateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.deactivatespeedlimitoverride.DeactivateSpeedLimitOverrideInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatespeedlimitoverride.UpdateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatespeedlimitoverride.UpdateSpeedLimitOverrideInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listspeedlimitoverrides.ListSpeedLimitOverrides;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listspeedlimitoverrides.ListSpeedLimitOverridesInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listspeedlimitoverrides.ListSpeedLimitOverridesOutput;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.requests.CreateSpeedLimitOverrideRequest;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.requests.UpdateSpeedLimitOverrideRequest;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses.SpeedLimitOverrideResponse;
import cm.lightway.navigation_service.shared.infrastructure.CurrentUserAccessor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/admin/navigation/speed-limits")
public class SpeedLimitOverrideController {

    private final CreateSpeedLimitOverride createOverride;
    private final UpdateSpeedLimitOverride updateOverride;
    private final DeactivateSpeedLimitOverride deactivateOverride;
    private final ListSpeedLimitOverrides listOverrides;
    private final CurrentUserAccessor currentUser;

    public SpeedLimitOverrideController(
            CreateSpeedLimitOverride createOverride,
            UpdateSpeedLimitOverride updateOverride,
            DeactivateSpeedLimitOverride deactivateOverride,
            ListSpeedLimitOverrides listOverrides,
            CurrentUserAccessor currentUser) {
        this.createOverride = createOverride;
        this.updateOverride = updateOverride;
        this.deactivateOverride = deactivateOverride;
        this.listOverrides = listOverrides;
        this.currentUser = currentUser;
    }

    @PostMapping
    public ResponseEntity<SpeedLimitOverrideResponse> create(
            @Valid @RequestBody CreateSpeedLimitOverrideRequest request) {
        var result = createOverride.execute(new CreateSpeedLimitOverrideInput(
                request.segmentId(), request.limitKmh(), request.reason(), currentUser.require().id()));
        SpeedLimitOverrideResponse response = SpeedLimitOverrideResponse.from(result.override());
        return ResponseEntity.created(URI.create("/admin/navigation/speed-limits/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public SpeedLimitOverrideResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSpeedLimitOverrideRequest request) {
        var result = updateOverride.execute(new UpdateSpeedLimitOverrideInput(
                id, request.limitKmh(), request.reason(), currentUser.require().id()));
        return SpeedLimitOverrideResponse.from(result.override());
    }

    @PostMapping("/{id}/deactivate")
    public SpeedLimitOverrideResponse deactivate(@PathVariable UUID id) {
        var result = deactivateOverride.execute(new DeactivateSpeedLimitOverrideInput(id, currentUser.require().id()));
        return SpeedLimitOverrideResponse.from(result.override());
    }

    @GetMapping
    public SpeedLimitOverrideResponse.Page list(
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        ListSpeedLimitOverridesOutput result = listOverrides.execute(new ListSpeedLimitOverridesInput(active, page, size));
        return new SpeedLimitOverrideResponse.Page(
                result.overrides().stream().map(SpeedLimitOverrideResponse::from).toList(),
                result.totalElements(), result.page(), result.size());
    }
}