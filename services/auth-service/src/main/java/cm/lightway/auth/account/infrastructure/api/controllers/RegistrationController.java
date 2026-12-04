package cm.lightway.auth.account.infrastructure.api.controllers;

import cm.lightway.auth.account.application.usecases.commands.register.Register;
import cm.lightway.auth.account.application.usecases.commands.register.RegisterInput;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.infrastructure.api.requests.RegisterRequest;
import cm.lightway.auth.shared.infrastructure.api.TokensResponse;
import cm.lightway.auth.shared.infrastructure.web.RequestContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class RegistrationController {

    private final Register register;

    public RegistrationController(Register register) {
        this.register = register;
    }

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<TokensResponse> register(
            @Valid @RequestBody RegisterRequest body,
            HttpServletRequest request
    ) {
        System.out.println(body.name());
        System.out.println(body.email());
        System.out.println(body.password());
        System.out.println(body.phone());
        var output = register.execute(new RegisterInput(
                body.email(),
                body.name(),
                body.phone(),
                body.password(),
                Role.CONDUCTEUR,
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        System.out.println("Done");

        return ResponseEntity.status(HttpStatus.CREATED).body(TokensResponse.from(output.tokens()));
    }
}
