package cm.lightway.auth.account.infrastructure.api.controllers;

import cm.lightway.auth.account.application.usecases.commands.createstaffcredential.CreateStaffCredential;
import cm.lightway.auth.account.application.usecases.commands.createstaffcredential.CreateStaffCredentialInput;
import cm.lightway.auth.account.infrastructure.api.requests.CreateStaffCredentialRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/credentials")
public class InternalCredentialController {

    private final CreateStaffCredential createStaffCredential;

    public InternalCredentialController(CreateStaffCredential createStaffCredential) {
        this.createStaffCredential = createStaffCredential;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public void create(@Valid @RequestBody CreateStaffCredentialRequest body) {
        createStaffCredential.execute(new CreateStaffCredentialInput(
                body.userId(),
                body.email(),
                body.password(),
                body.role()
        ));
    }
}
