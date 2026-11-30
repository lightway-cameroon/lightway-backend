package cm.lightway.gateway.auth;

import cm.lightway.gateway.auth.AuthModels.*;
import cm.lightway.gateway.common.CallerToken;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestClient;

@Controller
public class AuthController {
    private final RestClient auth;

    public AuthController(@Qualifier("authRestClient") RestClient auth) {
        this.auth = auth;
    }

    @MutationMapping
    public Tokens register(@Argument RegisterInput input) {
        return post("/auth/register", input, Tokens.class, false);
    }

    @MutationMapping
    public Tokens login(@Argument LoginInput input) {
        return post("/auth/login", input, Tokens.class, false);
    }

    @MutationMapping
    public Tokens refreshToken(@Argument String refreshToken) {
        return post("/auth/refresh", Map.of("refreshToken", refreshToken), Tokens.class, false);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public boolean logout(@Argument String refreshToken) {
        post("/auth/logout", Map.of("refreshToken", refreshToken), Void.class, true);
        return true;
    }

    @MutationMapping
    public boolean requestPasswordReset(@Argument RequestPasswordResetInput input) {
        post("/auth/password/forgot", input, Void.class, false);
        return true;
    }

    @MutationMapping
    public boolean resetPassword(@Argument ResetPasswordInput input) {
        post("/auth/password/reset", input, Void.class, false);
        return true;
    }

    private <T> T post(String path, Object body, Class<T> type, boolean withToken) {
        RestClient.RequestBodySpec spec = auth.post().uri(path);
        String bearer = withToken ? CallerToken.bearer() : null;
        if (bearer != null) spec = spec.header("Authorization", bearer);
        return spec.body(body).retrieve().body(type);
    }
}
