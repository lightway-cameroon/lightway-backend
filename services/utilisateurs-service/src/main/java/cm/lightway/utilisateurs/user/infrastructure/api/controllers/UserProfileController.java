package cm.lightway.utilisateurs.user.infrastructure.api.controllers;

import cm.lightway.utilisateurs.shared.infrastructure.security.CurrentUserAccessor;
import cm.lightway.utilisateurs.shared.infrastructure.web.RequestContext;
import cm.lightway.utilisateurs.user.application.usecases.commands.updateprofile.UpdateProfile;
import cm.lightway.utilisateurs.user.application.usecases.commands.updateprofile.UpdateProfileInput;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofile.GetProfile;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofile.GetProfileInput;
import cm.lightway.utilisateurs.user.infrastructure.api.requests.UpdateProfileRequest;
import cm.lightway.utilisateurs.user.infrastructure.api.responses.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserProfileController {

    private final GetProfile getProfile;
    private final UpdateProfile updateProfile;
    private final CurrentUserAccessor currentUser;

    public UserProfileController(GetProfile getProfile, UpdateProfile updateProfile, CurrentUserAccessor currentUser) {
        this.getProfile = getProfile;
        this.updateProfile = updateProfile;
        this.currentUser = currentUser;
    }

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public UserResponse me() {
        var caller = currentUser.require();
        return UserResponse.from(getProfile.execute(new GetProfileInput(caller.id())).user());
    }

    @PatchMapping("/me")
    @Transactional
    public UserResponse update(@Valid @RequestBody UpdateProfileRequest body, HttpServletRequest request) {
        var caller = currentUser.require();
        var output = updateProfile.execute(new UpdateProfileInput(
                caller.id(),
                body.name(),
                body.phone(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return UserResponse.from(output.user());
    }
}
