package cm.lightway.gateway.common;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class CallerToken {
    private CallerToken() {}

    public static String bearer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth instanceof JwtAuthenticationToken t ? "Bearer " + t.getToken().getTokenValue() : null;
    }
}
