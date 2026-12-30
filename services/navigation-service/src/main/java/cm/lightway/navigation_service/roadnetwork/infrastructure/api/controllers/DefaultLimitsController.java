package cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatedefaultlimit.UpdateDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatedefaultlimit.UpdateDefaultLimitInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.getdefaultlimits.GetDefaultLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.getdefaultlimits.GetDefaultLimitsInput;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.requests.UpdateDefaultLimitRequest;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses.DefaultLimitResponse;
import cm.lightway.navigation_service.shared.infrastructure.CurrentUserAccessor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/navigation/default-limits")
public class DefaultLimitsController {

    private final GetDefaultLimits getDefaultLimits;
    private final UpdateDefaultLimit updateDefaultLimit;
    private final CurrentUserAccessor currentUser;

    public DefaultLimitsController(
            GetDefaultLimits getDefaultLimits,
            UpdateDefaultLimit updateDefaultLimit,
            CurrentUserAccessor currentUser) {
        this.getDefaultLimits = getDefaultLimits;
        this.updateDefaultLimit = updateDefaultLimit;
        this.currentUser = currentUser;
    }

    @GetMapping
    public DefaultLimitResponse.ListResponse list() {
        var result = getDefaultLimits.execute(new GetDefaultLimitsInput());
        return new DefaultLimitResponse.ListResponse(
                result.limits().stream().map(DefaultLimitResponse::from).toList());
    }

    @PutMapping
    public DefaultLimitResponse update(@Valid @RequestBody UpdateDefaultLimitRequest request) {
        var result = updateDefaultLimit.execute(new UpdateDefaultLimitInput(
                request.roadType(), request.limitKmh(), currentUser.require().id()));
        return DefaultLimitResponse.from(result.limit());
    }
}