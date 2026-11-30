package cm.lightway.gateway.users;

import cm.lightway.gateway.common.CallerToken;
import cm.lightway.gateway.users.UsersModels.*;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestClient;

@Controller
public class UsersController {
    private static final int MAX_SIZE = 100;
    private final RestClient users;

    public UsersController(@Qualifier("usersRestClient") RestClient users) {
        this.users = users;
    }

    // ---- utilisateur connecté ------------------------------------------------------------

    @QueryMapping
    @PreAuthorize("isAuthenticated()")
    public User me() {
        return users.get().uri("/users/me").header("Authorization", CallerToken.bearer()).retrieve().body(User.class);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public User updateMyProfile(@Argument UpdateProfileInput input) {
        return users.patch().uri("/users/me").header("Authorization", CallerToken.bearer())
                .body(input).retrieve().body(User.class);
    }

    @QueryMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public List<Consent> myConsents() {
        return users.get().uri("/users/me/consents").header("Authorization", CallerToken.bearer())
                .retrieve().body(new ParameterizedTypeReference<List<Consent>>() {});
    }

    @MutationMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public Consent setConsent(@Argument String purpose, @Argument boolean accepted, @Argument String textVersion) {
        return users.put().uri("/users/me/consents/{purpose}", purpose)
                .header("Authorization", CallerToken.bearer())
                .body(Map.of("accepted", accepted, "textVersion", textVersion))
                .retrieve().body(Consent.class);
    }

    // ---- administration ------------------------------------------------------------------

    @QueryMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public Page<User> users(@Argument int page, @Argument int size, @Argument String email, @Argument String status) {
        return users.get().uri(b -> {
                    b.path("/admin/users").queryParam("page", Math.max(0, page)).queryParam("size", clamp(size));
                    if (email != null && !email.isBlank()) b.queryParam("email", email);
                    if (status != null) b.queryParam("status", status);
                    return b.build();
                })
                .header("Authorization", CallerToken.bearer())
                .retrieve().body(new ParameterizedTypeReference<Page<User>>() {});
    }

    @QueryMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public User user(@Argument String id) {
        return users.get().uri("/admin/users/{id}", id).header("Authorization", CallerToken.bearer())
                .retrieve().body(User.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public User suspendUser(@Argument String id, @Argument String reason) {
        return users.patch().uri("/admin/users/{id}/suspend", id).header("Authorization", CallerToken.bearer())
                .body(Map.of("reason", reason)).retrieve().body(User.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public User reactivateUser(@Argument String id) {
        return users.patch().uri("/admin/users/{id}/reactivate", id).header("Authorization", CallerToken.bearer())
                .retrieve().body(User.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public User deleteUser(@Argument String id) {
        return users.delete().uri("/admin/users/{id}", id).header("Authorization", CallerToken.bearer())
                .retrieve().body(User.class);
    }

    @QueryMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public Page<AuditLog> auditLogs(@Argument int page, @Argument int size, @Argument String action,
                                    @Argument String targetType, @Argument String from, @Argument String to) {
        return users.get().uri(b -> {
                    b.path("/admin/audit-logs").queryParam("page", Math.max(0, page)).queryParam("size", clamp(size));
                    if (action != null) b.queryParam("action", action);
                    if (targetType != null) b.queryParam("targetType", targetType);
                    if (from != null) b.queryParam("from", from);
                    if (to != null) b.queryParam("to", to);
                    return b.build();
                })
                .header("Authorization", CallerToken.bearer())
                .retrieve().body(new ParameterizedTypeReference<Page<AuditLog>>() {});
    }

    private static int clamp(int size) {
        return Math.min(Math.max(1, size), MAX_SIZE);
    }
}
