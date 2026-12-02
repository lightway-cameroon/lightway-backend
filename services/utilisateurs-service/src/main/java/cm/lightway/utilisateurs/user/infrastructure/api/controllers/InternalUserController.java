package cm.lightway.utilisateurs.user.infrastructure.api.controllers;

import cm.lightway.utilisateurs.shared.infrastructure.web.RequestContext;
import cm.lightway.utilisateurs.user.application.usecases.commands.createuser.CreateUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.createuser.CreateUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUserInput;
import cm.lightway.utilisateurs.user.infrastructure.api.requests.CreateUserRequest;
import cm.lightway.utilisateurs.user.infrastructure.api.responses.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.UUID;

@RestController
@RequestMapping("/internal/users")
public class InternalUserController {

    private final CreateUser createUser;
    private final DeleteUser deleteUser;

    public InternalUserController(CreateUser createUser, DeleteUser deleteUser) {
        this.createUser = createUser;
        this.deleteUser = deleteUser;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest body, HttpServletRequest request) {
        var output = createUser.execute(new CreateUserInput(
                body.email(),
                body.name(),
                body.phone(),
                body.role(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        System.out.println("User created with ID: " + output.user().id());
        var response = UserResponse.from(output.user());
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> compensate(@PathVariable UUID id, HttpServletRequest request) {
        deleteUser.execute(new DeleteUserInput(
                id,
                null,
                true,
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
