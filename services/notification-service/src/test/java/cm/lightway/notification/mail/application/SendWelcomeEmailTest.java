package cm.lightway.notification.mail.application;

import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMail;
import cm.lightway.notification.mail.application.usecases.commands.sendwelcomeemail.SendWelcomeEmail;
import cm.lightway.notification.mail.application.usecases.commands.sendwelcomeemail.SendWelcomeEmailInput;
import cm.lightway.notification.mail.domain.entities.MailMessage;
import cm.lightway.notification.mail.domain.enums.MailDeliveryStatus;
import cm.lightway.notification.mail.domain.valueobjects.MailTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SendWelcomeEmailTest {

    private List<MailMessage> sentMessages;
    private SendWelcomeEmail sendWelcomeEmail;

    @BeforeEach
    void setUp() {
        sentMessages = new ArrayList<>();
        SendMail sendMail = new SendMail(
                message -> {
                    sentMessages.add(message);
                    return MailDeliveryStatus.SENT;
                },
                name -> Optional.of(new MailTemplate(
                        "welcome",
                        "Bienvenue",
                        "Bonjour {{name}} ({{email}}) - {{role}}",
                        "<p>Bonjour {{name}} - {{role}}</p>"
                )),
                Clock.fixed(Instant.parse("2026-12-21T20:00:00Z"), ZoneOffset.UTC)
        );
        sendWelcomeEmail = new SendWelcomeEmail(sendMail);
    }

    @Test
    void sendsWelcomeEmailUsingEmailPrefixWhenNameIsMissing() {
        var output = sendWelcomeEmail.execute(new SendWelcomeEmailInput(
                UUID.randomUUID(),
                "jean.dupont@lightway.cm",
                null,
                "conducteur",
                "ACTIF"
        ));

        assertTrue(output.isPresent());
        assertEquals(1, sentMessages.size());
        assertEquals("Bonjour jean.dupont (jean.dupont@lightway.cm) - CONDUCTEUR", sentMessages.getFirst().textBody());
    }

    @Test
    void skipsWelcomeEmailWhenStatusIsNotActive() {
        var output = sendWelcomeEmail.execute(new SendWelcomeEmailInput(
                UUID.randomUUID(),
                "jean@lightway.cm",
                "Jean",
                "CONDUCTEUR",
                "SUSPENDU"
        ));

        assertTrue(output.isEmpty());
        assertTrue(sentMessages.isEmpty());
    }
}
