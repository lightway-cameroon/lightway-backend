package cm.lightway.auth.session.infrastructure.api.controllers;

import cm.lightway.auth.session.application.usecases.commands.login.Login;
import cm.lightway.auth.session.application.usecases.commands.login.LoginInput;
import cm.lightway.auth.session.application.usecases.commands.logout.Logout;
import cm.lightway.auth.session.application.usecases.commands.logout.LogoutInput;
import cm.lightway.auth.session.application.usecases.commands.refreshtoken.RefreshToken;
import cm.lightway.auth.session.application.usecases.commands.refreshtoken.RefreshTokenInput;
import cm.lightway.auth.session.infrastructure.api.requests.LoginRequest;
import cm.lightway.auth.session.infrastructure.api.requests.LogoutRequest;
import cm.lightway.auth.session.infrastructure.api.requests.RefreshTokenRequest;
import cm.lightway.auth.shared.domain.exception.DomainException;
import cm.lightway.auth.shared.infrastructure.api.TokensResponse;
import cm.lightway.auth.shared.infrastructure.web.RequestContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class SessionController {

    private final Login login;
    private final RefreshToken refreshToken;
    private final Logout logout;

    public SessionController(Login login, RefreshToken refreshToken, Logout logout) {
        this.login = login;
        this.refreshToken = refreshToken;
        this.logout = logout;
    }

    @PostMapping("/login")
    @Transactional(noRollbackFor = DomainException.class)
    public ResponseEntity<TokensResponse> login(
            @Valid @RequestBody LoginRequest body,
            HttpServletRequest request
    ) {
        var output = login.execute(new LoginInput(
                body.email(),
                body.password(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return ResponseEntity.ok(TokensResponse.from(output.tokens()));
    }

    @PostMapping("/refresh")
    @Transactional(noRollbackFor = DomainException.class)
    public ResponseEntity<TokensResponse> refresh(@Valid @RequestBody RefreshTokenRequest body) {
        var output = refreshToken.execute(new RefreshTokenInput(body.refreshToken()));
        return ResponseEntity.ok(TokensResponse.from(output.tokens()));
    }

    @PostMapping("/logout")
    @Transactional
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest body) {
        logout.execute(new LogoutInput(body.refreshToken()));
        return ResponseEntity.noContent().build();
    }
}
