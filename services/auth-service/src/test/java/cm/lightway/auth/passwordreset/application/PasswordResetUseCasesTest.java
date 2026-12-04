package cm.lightway.auth.passwordreset.application;

import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.valueobjects.PasswordHash;
import cm.lightway.auth.passwordreset.application.gateways.EmailSender;
import cm.lightway.auth.passwordreset.application.usecases.commands.confirmpasswordreset.ConfirmPasswordReset;
import cm.lightway.auth.passwordreset.application.usecases.commands.confirmpasswordreset.ConfirmPasswordResetInput;
import cm.lightway.auth.passwordreset.application.usecases.commands.requestpasswordreset.RequestPasswordReset;
import cm.lightway.auth.passwordreset.application.usecases.commands.requestpasswordreset.RequestPasswordResetInput;
import cm.lightway.auth.passwordreset.domain.events.PasswordChanged;
import cm.lightway.auth.passwordreset.domain.events.PasswordResetRequested;
import cm.lightway.auth.passwordreset.domain.exceptions.InvalidResetTokenException;
import cm.lightway.auth.session.application.services.SessionTokenService;
import cm.lightway.auth.shared.domain.valueobjects.Email;
import cm.lightway.auth.support.FakeJwtSigner;
import cm.lightway.auth.support.FakePasswordHasher;
import cm.lightway.auth.support.InMemoryCredentialAccess;
import cm.lightway.auth.support.InMemoryCredentialRepository;
import cm.lightway.auth.support.InMemoryPasswordResetTokenRepository;
import cm.lightway.auth.support.InMemoryRefreshTokenRepository;
import cm.lightway.auth.support.MutableClock;
import cm.lightway.auth.support.RecordingEventPublisher;
import cm.lightway.auth.support.SequentialTokenGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordResetUseCasesTest {

    private MutableClock clock;
    private InMemoryCredentialRepository credentials;
    private InMemoryRefreshTokenRepository refreshTokens;
    private InMemoryPasswordResetTokenRepository resetTokens;
    private RecordingEventPublisher events;
    private List<String> sentTokens;
    private FakePasswordHasher passwordHasher;
    private SessionTokenService sessionTokenService;
    private RequestPasswordReset requestPasswordReset;
    private ConfirmPasswordReset confirmPasswordReset;
    private UUID userId;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-11-21T09:15:32Z"));
        credentials = new InMemoryCredentialRepository();
        refreshTokens = new InMemoryRefreshTokenRepository();
        resetTokens = new InMemoryPasswordResetTokenRepository();
        events = new RecordingEventPublisher();
        sentTokens = new ArrayList<>();
        passwordHasher = new FakePasswordHasher();
        InMemoryCredentialAccess credentialAccess = new InMemoryCredentialAccess(credentials);
        SequentialTokenGenerator tokenGenerator = new SequentialTokenGenerator();
        sessionTokenService = new SessionTokenService(
                refreshTokens, new FakeJwtSigner(), tokenGenerator, clock);
        EmailSender emailSender = (to, token, expiresAt) -> sentTokens.add(token);

        requestPasswordReset = new RequestPasswordReset(
                credentialAccess, resetTokens, tokenGenerator, emailSender, events, clock);
        confirmPasswordReset = new ConfirmPasswordReset(
                resetTokens, credentialAccess, passwordHasher, sessionTokenService, events, clock);

        userId = UUID.randomUUID();
        credentials.save(Credential.create(
                userId,
                Email.of("ada@lightway.cm"),
                PasswordHash.of(passwordHasher.hash("AncienMotDePasse2026!")),
                Role.CONDUCTEUR,
                clock.instant()
        ));
    }

    @Test
    void ignoresUnknownEmailSilently() {
        requestPasswordReset.execute(new RequestPasswordResetInput("inconnu@lightway.cm", "corr", "10.0.0.1"));

        assertTrue(sentTokens.isEmpty());
        assertTrue(events.events().isEmpty());
    }

    @Test
    void resetsPasswordRevokesAllSessionsAndRejectsReuse() {
        sessionTokenService.issueFor(userId, "CONDUCTEUR");
        requestPasswordReset.execute(new RequestPasswordResetInput("ada@lightway.cm", "corr", "10.0.0.1"));

        assertEquals(1, sentTokens.size());
        assertTrue(events.events().stream().anyMatch(PasswordResetRequested.class::isInstance));
        String token = sentTokens.get(0);

        confirmPasswordReset.execute(new ConfirmPasswordResetInput(
                token, "NouveauMotDePasse2026!", "corr", "10.0.0.1"));

        Credential updated = credentials.findByUserId(userId).orElseThrow();
        assertTrue(passwordHasher.matches("NouveauMotDePasse2026!", updated.passwordHash().value()));
        assertTrue(refreshTokens.all().values().stream().allMatch(rt -> rt.isRevoked()));
        assertTrue(events.events().stream().anyMatch(PasswordChanged.class::isInstance));

        assertThrows(InvalidResetTokenException.class, () ->
                confirmPasswordReset.execute(new ConfirmPasswordResetInput(
                        token, "EncoreUnAutre2026!", "corr", "10.0.0.1")));
    }

    @Test
    void rejectsExpiredResetToken() {
        requestPasswordReset.execute(new RequestPasswordResetInput("ada@lightway.cm", "corr", "10.0.0.1"));
        String token = sentTokens.get(0);

        clock.advance(Duration.ofMinutes(31));

        assertThrows(InvalidResetTokenException.class, () ->
                confirmPasswordReset.execute(new ConfirmPasswordResetInput(
                        token, "NouveauMotDePasse2026!", "corr", "10.0.0.1")));
    }
}
