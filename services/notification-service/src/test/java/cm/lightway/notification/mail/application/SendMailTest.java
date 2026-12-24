package cm.lightway.notification.mail.application;

import cm.lightway.notification.mail.application.gateways.MailSender;
import cm.lightway.notification.mail.application.gateways.MailTemplateRepository;
import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMail;
import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMailInput;
import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMailOutput;
import cm.lightway.notification.mail.domain.entities.MailMessage;
import cm.lightway.notification.mail.domain.enums.MailDeliveryStatus;
import cm.lightway.notification.mail.domain.exceptions.MailTemplateNotFoundException;
import cm.lightway.notification.mail.domain.valueobjects.MailTemplate;
import cm.lightway.notification.shared.domain.exception.DomainValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SendMailTest {

    private List<MailMessage> sentMessages;
    private MailTemplateRepository templateRepository;
    private Clock clock;
    private SendMail sendMail;

    @BeforeEach
    void setUp() {
        sentMessages = new ArrayList<>();
        MailSender fakeSender = message -> {
            sentMessages.add(message);
            return MailDeliveryStatus.SENT;
        };
        templateRepository = name -> "welcome".equals(name)
                ? Optional.of(new MailTemplate(
                        "welcome",
                        "Bienvenue {{name}}",
                        "Salut {{name}} ({{email}})",
                        "<p>Salut <strong>{{name}}</strong> ({{email}})</p>"
                ))
                : Optional.empty();
        clock = Clock.fixed(Instant.parse("2026-12-21T20:00:00Z"), ZoneOffset.UTC);
        sendMail = new SendMail(fakeSender, templateRepository, clock);
    }

    @Test
    void sendsPersonalizedMailFromTemplate() {
        SendMailOutput output = sendMail.execute(new SendMailInput(
                "Ada@LightWay.cm ",
                "Ada <Team>",
                null,
                null,
                null,
                "welcome",
                Map.of("role", "CONDUCTEUR")
        ));

        assertEquals("ada@lightway.cm", output.to());
        assertEquals(MailDeliveryStatus.SENT, output.status());
        assertEquals(clock.instant(), output.sentAt());
        assertEquals(1, sentMessages.size());

        MailMessage sent = sentMessages.getFirst();
        assertEquals("Bienvenue Ada <Team>", sent.subject());
        assertEquals("Salut Ada <Team> (ada@lightway.cm)", sent.textBody());
        assertEquals("<p>Salut <strong>Ada &lt;Team&gt;</strong> (ada@lightway.cm)</p>", sent.htmlBody());
    }

    @Test
    void sendsDirectPersonalizedMailWithoutTemplate() {
        SendMailOutput output = sendMail.execute(new SendMailInput(
                "paul@lightway.cm",
                "Paul",
                "Alerte pour {{name}}",
                "Bonjour {{name}}, votre trajet est prêt.",
                null,
                null,
                Map.of()
        ));

        assertEquals(MailDeliveryStatus.SENT, output.status());
        assertEquals("Alerte pour Paul", sentMessages.getFirst().subject());
        assertEquals("Bonjour Paul, votre trajet est prêt.", sentMessages.getFirst().textBody());
    }

    @Test
    void throwsWhenTemplateDoesNotExist() {
        assertThrows(MailTemplateNotFoundException.class, () -> sendMail.execute(new SendMailInput(
                "paul@lightway.cm",
                "Paul",
                null,
                null,
                null,
                "unknown",
                Map.of()
        )));
        assertTrue(sentMessages.isEmpty());
    }

    @Test
    void throwsWhenBodyAndTemplateAreMissing() {
        assertThrows(DomainValidationException.class, () -> sendMail.execute(new SendMailInput(
                "paul@lightway.cm",
                "Paul",
                "Sujet seul",
                null,
                "   ",
                null,
                Map.of()
        )));
        assertTrue(sentMessages.isEmpty());
    }
}
