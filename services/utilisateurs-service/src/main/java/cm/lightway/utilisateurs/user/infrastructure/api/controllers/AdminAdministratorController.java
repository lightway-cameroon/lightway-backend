package cm.lightway.utilisateurs.user.infrastructure.api.controllers;

import cm.lightway.utilisateurs.shared.infrastructure.security.CurrentUserAccessor;
import cm.lightway.utilisateurs.shared.infrastructure.web.RequestContext;
import cm.lightway.utilisateurs.user.application.usecases.commands.createadministrator.CreateAdministrator;
import cm.lightway.utilisateurs.user.application.usecases.commands.createadministrator.CreateAdministratorInput;
import cm.lightway.utilisateurs.user.infrastructure.api.requests.CreateAdministratorRequest;
import cm.lightway.utilisateurs.user.infrastructure.api.responses.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/admin/administrators")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminAdministratorController {

    private final CreateAdministrator createAdministrator;
    private final CurrentUserAccessor currentUser;

    public AdminAdministratorController(CreateAdministrator createAdministrator, CurrentUserAccessor currentUser) {
        this.createAdministrator = createAdministrator;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public UserResponse create(@Valid @RequestBody CreateAdministratorRequest body, HttpServletRequest request) {
        var caller = currentUser.require();
        var output = createAdministrator.execute(new CreateAdministratorInput(
                caller.id(),
                body.email(),
                body.name(),
                body.phone(),
                body.password(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return UserResponse.from(output.user());
    }
}
