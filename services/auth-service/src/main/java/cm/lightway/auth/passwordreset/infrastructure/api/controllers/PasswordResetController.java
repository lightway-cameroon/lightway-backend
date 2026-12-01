package cm.lightway.auth.passwordreset.infrastructure.api.controllers;

import cm.lightway.auth.passwordreset.application.usecases.commands.confirmpasswordreset.ConfirmPasswordReset;
import cm.lightway.auth.passwordreset.application.usecases.commands.confirmpasswordreset.ConfirmPasswordResetInput;
import cm.lightway.auth.passwordreset.application.usecases.commands.requestpasswordreset.RequestPasswordReset;
import cm.lightway.auth.passwordreset.application.usecases.commands.requestpasswordreset.RequestPasswordResetInput;
import cm.lightway.auth.passwordreset.infrastructure.api.requests.ForgotPasswordRequest;
import cm.lightway.auth.passwordreset.infrastructure.api.requests.ResetPasswordRequest;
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
@RequestMapping("/auth/password")
public class PasswordResetController {

    private final RequestPasswordReset requestPasswordReset;
    private final ConfirmPasswordReset confirmPasswordReset;

    public PasswordResetController(
            RequestPasswordReset requestPasswordReset,
            ConfirmPasswordReset confirmPasswordReset
    ) {
        this.requestPasswordReset = requestPasswordReset;
        this.confirmPasswordReset = confirmPasswordReset;
    }

    @PostMapping("/forgot")
    @Transactional
    public ResponseEntity<Void> forgot(
            @Valid @RequestBody ForgotPasswordRequest body,
            HttpServletRequest request
    ) {
        requestPasswordReset.execute(new RequestPasswordResetInput(
                body.email(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset")
    @Transactional
    public ResponseEntity<Void> reset(
            @Valid @RequestBody ResetPasswordRequest body,
            HttpServletRequest request
    ) {
        confirmPasswordReset.execute(new ConfirmPasswordResetInput(
                body.token(),
                body.newPassword(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return ResponseEntity.noContent().build();
    }
}
