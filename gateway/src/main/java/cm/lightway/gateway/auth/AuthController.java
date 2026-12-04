package cm.lightway.gateway.auth;

import cm.lightway.gateway.auth.AuthModels.*;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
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
        return post("/auth/register", input, Tokens.class);
    }

    @MutationMapping
    public Tokens login(@Argument LoginInput input) {
        return post("/auth/login", input, Tokens.class);
    }

    @MutationMapping
    public Tokens refreshToken(@Argument String refreshToken) {
        return post("/auth/refresh", Map.of("refreshToken", refreshToken), Tokens.class);
    }

    @MutationMapping
    public boolean logout(@Argument String refreshToken) {
        post("/auth/logout", Map.of("refreshToken", refreshToken), Void.class);
        return true;
    }

    @MutationMapping
    public boolean requestPasswordReset(@Argument RequestPasswordResetInput input) {
        post("/auth/password/forgot", input, Void.class);
        return true;
    }

    @MutationMapping
    public boolean resetPassword(@Argument ResetPasswordInput input) {
        post("/auth/password/reset", input, Void.class);
        return true;
    }

    private <T> T post(String path, Object body, Class<T> type) {
        return auth.post().uri(path).body(body).retrieve().body(type);
    }
}
