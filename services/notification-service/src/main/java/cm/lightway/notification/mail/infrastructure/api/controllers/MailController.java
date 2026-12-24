package cm.lightway.notification.mail.infrastructure.api.controllers;

import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMail;
import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMailInput;
import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMailOutput;
import cm.lightway.notification.mail.infrastructure.api.requests.SendMailRequest;
import cm.lightway.notification.mail.infrastructure.api.responses.SendMailResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/mail")
@Tag(name = "Mail interne", description = "API interne synchrone d'envoi d'e-mails personnalisés.")
public class MailController {

    private final SendMail sendMail;

    public MailController(SendMail sendMail) {
        this.sendMail = sendMail;
    }

    @PostMapping("/send")
    @Operation(summary = "Envoyer un e-mail personnalisé de façon synchrone")
    public ResponseEntity<SendMailResponse> send(@Valid @RequestBody SendMailRequest body) {
        SendMailOutput output = sendMail.execute(new SendMailInput(
                body.to(),
                body.recipientName(),
                body.subject(),
                body.textBody(),
                body.htmlBody(),
                body.template(),
                body.variables()
        ));
        return ResponseEntity.ok(SendMailResponse.from(output));
    }
}
