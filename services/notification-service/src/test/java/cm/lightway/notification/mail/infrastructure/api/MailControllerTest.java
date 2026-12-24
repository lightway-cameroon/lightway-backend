package cm.lightway.notification.mail.infrastructure.api;

import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMail;
import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMailOutput;
import cm.lightway.notification.mail.domain.enums.MailDeliveryStatus;
import cm.lightway.notification.mail.domain.exceptions.MailDeliveryException;
import cm.lightway.notification.mail.infrastructure.api.controllers.MailController;
import cm.lightway.notification.shared.infrastructure.exception.GlobalExceptionHandler;
import cm.lightway.notification.shared.infrastructure.security.InternalTokenFilter;
import cm.lightway.notification.shared.infrastructure.security.ProblemWriter;
import cm.lightway.notification.shared.infrastructure.security.SecurityConfig;
import cm.lightway.notification.shared.infrastructure.web.CorrelationIdFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = MailController.class)
@Import({
        SecurityConfig.class,
        InternalTokenFilter.class,
        ProblemWriter.class,
        CorrelationIdFilter.class,
        GlobalExceptionHandler.class
})
@TestPropertySource(properties = "app.internal-token=test-internal-token")
class MailControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SendMail sendMail;

    @Test
    void rejectsRequestWithoutInternalToken() throws Exception {
        mockMvc.perform(post("/internal/mail/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"ada@lightway.cm","subject":"Hello","textBody":"World"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void sendsMailSynchronouslyWithValidInternalToken() throws Exception {
        UUID messageId = UUID.randomUUID();
        Instant sentAt = Instant.parse("2026-12-21T20:00:00Z");
        when(sendMail.execute(any())).thenReturn(new SendMailOutput(
                messageId,
                "ada@lightway.cm",
                MailDeliveryStatus.SENT,
                sentAt
        ));

        mockMvc.perform(post("/internal/mail/send")
                        .header("X-Internal-Token", "test-internal-token")
                        .header("X-Correlation-Id", "corr-mail-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"ada@lightway.cm","recipientName":"Ada","subject":"Bienvenue","textBody":"Bonjour {{name}}"}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Correlation-Id", "corr-mail-1"))
                .andExpect(jsonPath("$.messageId").value(messageId.toString()))
                .andExpect(jsonPath("$.to").value("ada@lightway.cm"))
                .andExpect(jsonPath("$.status").value("SENT"));
    }

    @Test
    void mapsMailDeliveryFailureTo502ProblemDetails() throws Exception {
        when(sendMail.execute(any())).thenThrow(new MailDeliveryException("SMTP indisponible"));

        mockMvc.perform(post("/internal/mail/send")
                        .header("X-Internal-Token", "test-internal-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"ada@lightway.cm","subject":"Bienvenue","textBody":"Bonjour"}
                                """))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value("MAIL_DELIVERY_FAILED"));
    }

    @Test
    void returnsValidationErrorForInvalidEmail() throws Exception {
        mockMvc.perform(post("/internal/mail/send")
                        .header("X-Internal-Token", "test-internal-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"not-an-email","subject":"Bienvenue","textBody":"Bonjour"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }
}
