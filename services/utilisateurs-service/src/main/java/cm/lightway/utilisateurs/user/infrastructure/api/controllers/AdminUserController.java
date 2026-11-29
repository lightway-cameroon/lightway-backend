package cm.lightway.utilisateurs.user.infrastructure.api.controllers;

import cm.lightway.utilisateurs.shared.infrastructure.api.PageResponse;
import cm.lightway.utilisateurs.shared.infrastructure.security.CurrentUserAccessor;
import cm.lightway.utilisateurs.shared.infrastructure.web.RequestContext;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.reactivateuser.ReactivateUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.reactivateuser.ReactivateUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.suspenduser.SuspendUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.suspenduser.SuspendUserInput;
import cm.lightway.utilisateurs.user.application.usecases.queries.getuserbyid.GetUserById;
import cm.lightway.utilisateurs.user.application.usecases.queries.getuserbyid.GetUserByIdInput;
import cm.lightway.utilisateurs.user.application.usecases.queries.listusers.ListUsers;
import cm.lightway.utilisateurs.user.application.usecases.queries.listusers.ListUsersInput;
import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;
import cm.lightway.utilisateurs.user.infrastructure.api.requests.SuspendUserRequest;
import cm.lightway.utilisateurs.user.infrastructure.api.responses.UserResponse;
import cm.lightway.utilisateurs.user.infrastructure.api.responses.UserSummaryResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/admin/users")
@Validated
public class AdminUserController {

    private final ListUsers listUsers;
    private final GetUserById getUserById;
    private final SuspendUser suspendUser;
    private final ReactivateUser reactivateUser;
    private final DeleteUser deleteUser;
    private final CurrentUserAccessor currentUser;

    public AdminUserController(
            ListUsers listUsers,
            GetUserById getUserById,
            SuspendUser suspendUser,
            ReactivateUser reactivateUser,
            DeleteUser deleteUser,
            CurrentUserAccessor currentUser
    ) {
        this.listUsers = listUsers;
        this.getUserById = getUserById;
        this.suspendUser = suspendUser;
        this.reactivateUser = reactivateUser;
        this.deleteUser = deleteUser;
        this.currentUser = currentUser;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public PageResponse<UserSummaryResponse> list(
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false) String email,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        var caller = currentUser.require();
        var result = listUsers.execute(new ListUsersInput(caller.id(), status, email, page, size)).page();
        return PageResponse.of(result, result.items().stream().map(UserSummaryResponse::from).toList());
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public UserResponse get(@PathVariable UUID id) {
        var caller = currentUser.require();
        return UserResponse.from(getUserById.execute(new GetUserByIdInput(id, caller.id())).user());
    }

    @PatchMapping("/{id}/suspend")
    @Transactional
    public UserResponse suspend(@PathVariable UUID id, @Valid @RequestBody SuspendUserRequest body, HttpServletRequest request) {
        var caller = currentUser.require();
        var output = suspendUser.execute(new SuspendUserInput(
                id,
                caller.id(),
                body.reason(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return UserResponse.from(output.user());
    }

    @PatchMapping("/{id}/reactivate")
    @Transactional
    public UserResponse reactivate(@PathVariable UUID id, HttpServletRequest request) {
        var caller = currentUser.require();
        var output = reactivateUser.execute(new ReactivateUserInput(
                id,
                caller.id(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return UserResponse.from(output.user());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public UserResponse delete(@PathVariable UUID id, HttpServletRequest request) {
        var caller = currentUser.require();
        var output = deleteUser.execute(new DeleteUserInput(
                id,
                caller.id(),
                false,
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return UserResponse.from(output.user());
    }
}
