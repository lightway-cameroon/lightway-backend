package cm.lightway.utilisateurs.shared.infrastructure.security;

import cm.lightway.utilisateurs.shared.application.AccountAccess;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class AccountStatusFilter extends OncePerRequestFilter {

    private final AccountAccess accountAccess;
    private final ProblemWriter problemWriter;

    public AccountStatusFilter(AccountAccess accountAccess, ProblemWriter problemWriter) {
        this.accountAccess = accountAccess;
        this.problemWriter = problemWriter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        if (!path.startsWith("/users") && !path.startsWith("/admin")) {
            filterChain.doFilter(request, response);
            return;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            filterChain.doFilter(request, response);
            return;
        }
        UUID userId;
        try {
            userId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException exception) {
            problemWriter.write(response, HttpStatus.UNAUTHORIZED.value(), "UNAUTHENTICATED", "Non authentifié", "Jeton invalide");
            return;
        }
        var account = accountAccess.find(userId).orElse(null);
        if (account == null) {
            problemWriter.write(response, HttpStatus.FORBIDDEN.value(), "ACCOUNT_NOT_ACTIVE", "Compte inactif", "Ce compte n'est plus actif");
            return;
        }
        boolean selfRead = "GET".equals(request.getMethod())
                && ("/users/me".equals(path)
                || "/users/me/photo".equals(path)
                || ("/users/" + userId + "/photo").equals(path));
        boolean readable = "ACTIF".equals(account.status()) || "SUSPENDU".equals(account.status());
        if (selfRead && readable) {
            filterChain.doFilter(request, response);
            return;
        }
        if (!"ACTIF".equals(account.status())) {
            problemWriter.write(response, HttpStatus.FORBIDDEN.value(), "ACCOUNT_NOT_ACTIVE", "Compte inactif", "Ce compte n'est plus actif");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
