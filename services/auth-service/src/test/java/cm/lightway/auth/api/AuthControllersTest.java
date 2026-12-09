package cm.lightway.auth.api;

import cm.lightway.auth.account.application.usecases.commands.register.Register;
import cm.lightway.auth.account.application.usecases.commands.register.RegisterOutput;
import cm.lightway.auth.account.domain.exceptions.EmailAlreadyUsedException;
import cm.lightway.auth.account.infrastructure.api.controllers.RegistrationController;
import cm.lightway.auth.passwordreset.application.usecases.commands.confirmpasswordreset.ConfirmPasswordReset;
import cm.lightway.auth.passwordreset.application.usecases.commands.requestpasswordreset.RequestPasswordReset;
import cm.lightway.auth.passwordreset.infrastructure.api.controllers.PasswordResetController;
import cm.lightway.auth.session.application.usecases.commands.login.Login;
import cm.lightway.auth.session.application.usecases.commands.login.LoginOutput;
import cm.lightway.auth.session.application.usecases.commands.logout.Logout;
import cm.lightway.auth.session.application.usecases.commands.refreshtoken.RefreshToken;
import cm.lightway.auth.session.application.usecases.commands.refreshtoken.RefreshTokenOutput;
import cm.lightway.auth.session.application.usecases.queries.getpublickeys.GetPublicKeys;
import cm.lightway.auth.session.application.usecases.queries.getpublickeys.GetPublicKeysOutput;
import cm.lightway.auth.session.domain.exceptions.RefreshTokenReuseException;
import cm.lightway.auth.session.infrastructure.api.controllers.JwksController;
import cm.lightway.auth.session.infrastructure.api.controllers.SessionController;
import cm.lightway.auth.shared.application.IssuedTokens;
import cm.lightway.auth.shared.domain.exception.InvalidCredentialsException;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.BootstrapProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.JwtProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.MailProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.RabbitProperties;
import cm.lightway.auth.shared.infrastructure.configuration.AuthProperties.RateLimitProperties;
import cm.lightway.auth.shared.infrastructure.exception.GlobalExceptionHandler;
import cm.lightway.auth.shared.infrastructure.security.InternalTokenFilter;
import cm.lightway.auth.shared.infrastructure.security.ProblemWriter;
import cm.lightway.auth.shared.infrastructure.security.RateLimitFilter;
import cm.lightway.auth.shared.infrastructure.security.SecurityConfig;
import cm.lightway.auth.shared.infrastructure.web.CorrelationIdFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        RegistrationController.class,
        SessionController.class,
        PasswordResetController.class,
        JwksController.class
})
@Import({
        SecurityConfig.class,
        RateLimitFilter.class,
        InternalTokenFilter.class,
        ProblemWriter.class,
        CorrelationIdFilter.class,
        GlobalExceptionHandler.class,
        AuthControllersTest.TestSupportConfig.class
})
class AuthControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Register register;

    @MockitoBean
    private Login login;

    @MockitoBean
    private RefreshToken refreshToken;

    @MockitoBean
    private Logout logout;

    @MockitoBean
    private RequestPasswordReset requestPasswordReset;

    @MockitoBean
    private ConfirmPasswordReset confirmPasswordReset;

    @MockitoBean
    private GetPublicKeys getPublicKeys;

    @Test
    void registersAndReturns201WithCorrelationId() throws Exception {
        when(register.execute(any())).thenReturn(new RegisterOutput(
                UUID.randomUUID(),
                new IssuedTokens("jwt-1", "refresh-1", 900)
        ));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Correlation-Id", "corr-reg-1")
                        .content("""
                                {"email":"ada@lightway.cm","name":"Ada Nguetsa","password":"SecuriteRoutiere2026!"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("X-Correlation-Id", "corr-reg-1"))
                .andExpect(jsonPath("$.accessToken").value("jwt-1"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-1"))
                .andExpect(jsonPath("$.expiresIn").value(900));
    }

    @Test
    void mapsConflictAndValidationErrorsToProblemDetails() throws Exception {
        when(register.execute(any())).thenThrow(new EmailAlreadyUsedException());

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ada@lightway.cm","name":"Ada","password":"SecuriteRoutiere2026!"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_USED"))
                .andExpect(jsonPath("$.type").value("urn:lightway:error:EMAIL_ALREADY_USED"));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"invalide","name":"","password":"123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void enforcesRateLimitOnLogin() throws Exception {
        when(login.execute(any())).thenThrow(new InvalidCredentialsException());

        String body = """
                {"email":"ada@lightway.cm","password":"MauvaisMotDePasse"}
                """;
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("X-Forwarded-For", "198.51.100.42")
                            .content(body))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
        }

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Forwarded-For", "198.51.100.42")
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RATE_LIMITED"));
    }

    @Test
    void exposesJwksAndDeniesUnknownEndpoints() throws Exception {
        when(getPublicKeys.execute()).thenReturn(new GetPublicKeysOutput(Map.of("keys", List.of())));
        when(login.execute(any())).thenReturn(new LoginOutput(new IssuedTokens("a", "r", 900)));

        mockMvc.perform(get("/.well-known/jwks.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys").isArray());

        mockMvc.perform(get("/internal/secret"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void handlesRefreshLogoutAndPasswordResetEndpoints() throws Exception {
        when(refreshToken.execute(any())).thenReturn(new RefreshTokenOutput(new IssuedTokens("a2", "r2", 900)));

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"r1"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("a2"))
                .andExpect(jsonPath("$.refreshToken").value("r2"));

        when(refreshToken.execute(any())).thenThrow(new RefreshTokenReuseException());
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"r1"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("REFRESH_TOKEN_REUSE"));

        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"r2"}
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/auth/password/forgot")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Forwarded-For", "198.51.100.55")
                        .content("""
                                {"email":"ada@lightway.cm"}
                                """))
                .andExpect(status().isAccepted());

        mockMvc.perform(post("/auth/password/reset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"tok-1","newPassword":"NouveauMotDePasse2026!"}
                                """))
                .andExpect(status().isNoContent());
    }

    @TestConfiguration
    static class TestSupportConfig {

        @Bean
        Clock clock() {
            return Clock.fixed(Instant.parse("2026-11-21T09:15:32Z"), ZoneOffset.UTC);
        }

        @Bean
        AuthProperties authProperties() {
            return new AuthProperties(
                    "internal-secret",
                    "http://localhost:8082",
                    2000,
                    new JwtProperties("lightway-auth", "lightway-api", 900, "", "kid-test", false),
                    new RateLimitProperties(true, 3, 60),
                    new BootstrapProperties("", "", ""),
                    new MailProperties(false, "no-reply@lightway.cm", ""),
                    new RabbitProperties("lightway.events")
            );
        }
    }
}
