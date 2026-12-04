package cm.lightway.auth.session.application;

import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.AccountStatus;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.valueobjects.PasswordHash;
import cm.lightway.auth.session.application.services.SessionTokenService;
import cm.lightway.auth.session.application.usecases.commands.login.Login;
import cm.lightway.auth.session.application.usecases.commands.login.LoginInput;
import cm.lightway.auth.session.application.usecases.commands.logout.Logout;
import cm.lightway.auth.session.application.usecases.commands.logout.LogoutInput;
import cm.lightway.auth.session.application.usecases.commands.refreshtoken.RefreshToken;
import cm.lightway.auth.session.application.usecases.commands.refreshtoken.RefreshTokenInput;
import cm.lightway.auth.session.domain.events.LoginFailed;
import cm.lightway.auth.session.domain.events.LoginSucceeded;
import cm.lightway.auth.session.domain.exceptions.InvalidRefreshTokenException;
import cm.lightway.auth.session.domain.exceptions.RefreshTokenReuseException;
import cm.lightway.auth.shared.domain.exception.AccountLockedException;
import cm.lightway.auth.shared.domain.exception.AccountSuspendedException;
import cm.lightway.auth.shared.domain.exception.InvalidCredentialsException;
import cm.lightway.auth.shared.domain.valueobjects.Email;
import cm.lightway.auth.support.FakeJwtSigner;
import cm.lightway.auth.support.FakePasswordHasher;
import cm.lightway.auth.support.InMemoryCredentialAccess;
import cm.lightway.auth.support.InMemoryCredentialRepository;
import cm.lightway.auth.support.InMemoryRefreshTokenRepository;
import cm.lightway.auth.support.MutableClock;
import cm.lightway.auth.support.RecordingEventPublisher;
import cm.lightway.auth.support.SequentialTokenGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionUseCasesTest {

    private MutableClock clock;
    private InMemoryCredentialRepository credentials;
    private InMemoryRefreshTokenRepository refreshTokens;
    private RecordingEventPublisher events;
    private Login login;
    private RefreshToken refreshToken;
    private Logout logout;
    private UUID userId;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-11-21T09:15:32Z"));
        credentials = new InMemoryCredentialRepository();
        refreshTokens = new InMemoryRefreshTokenRepository();
        events = new RecordingEventPublisher();
        FakePasswordHasher passwordHasher = new FakePasswordHasher();
        InMemoryCredentialAccess credentialAccess = new InMemoryCredentialAccess(credentials);
        SessionTokenService tokenService = new SessionTokenService(
                refreshTokens, new FakeJwtSigner(), new SequentialTokenGenerator(), clock);

        login = new Login(credentialAccess, passwordHasher, tokenService, events, clock);
        refreshToken = new RefreshToken(refreshTokens, credentialAccess, tokenService, clock);
        logout = new Logout(refreshTokens, clock);

        userId = UUID.randomUUID();
        credentials.save(Credential.create(
                userId,
                Email.of("ada@lightway.cm"),
                PasswordHash.of(passwordHasher.hash("SecuriteRoutiere2026!")),
                Role.CONDUCTEUR,
                clock.instant()
        ));
    }

    @Test
    void logsInActiveUserAndEmitsLoginSucceeded() {
        var result = login.execute(new LoginInput("ada@lightway.cm", "SecuriteRoutiere2026!", "corr", "10.0.0.1"));

        assertEquals(900, result.tokens().expiresIn());
        assertTrue(events.events().stream().anyMatch(LoginSucceeded.class::isInstance));
    }

    @Test
    void locksAccountAfterFiveFailedAttemptsAndPublishesHashedEmail() {
        for (int i = 0; i < 4; i++) {
            assertThrows(InvalidCredentialsException.class, () ->
                    login.execute(new LoginInput("ada@lightway.cm", "MauvaisMotDePasse", "corr", "10.0.0.1")));
        }
        assertThrows(AccountLockedException.class, () ->
                login.execute(new LoginInput("ada@lightway.cm", "MauvaisMotDePasse", "corr", "10.0.0.1")));

        assertThrows(AccountLockedException.class, () ->
                login.execute(new LoginInput("ada@lightway.cm", "SecuriteRoutiere2026!", "corr", "10.0.0.1")));

        LoginFailed failedEvent = events.events().stream()
                .filter(LoginFailed.class::isInstance)
                .map(LoginFailed.class::cast)
                .findFirst()
                .orElseThrow();
        assertFalse(failedEvent.emailHash().contains("@"));

        clock.advance(Duration.ofMinutes(16));
        var unlocked = login.execute(new LoginInput("ada@lightway.cm", "SecuriteRoutiere2026!", "corr", "10.0.0.1"));
        assertNotEquals("", unlocked.tokens().accessToken());
        assertEquals(0, credentials.findByUserId(userId).orElseThrow().failedAttempts());
    }

    @Test
    void refusesSuspendedAccountLogin() {
        Credential credential = credentials.findByUserId(userId).orElseThrow();
        credential.syncStatus(AccountStatus.SUSPENDU, clock.instant().plusSeconds(1));
        credentials.save(credential);

        assertThrows(AccountSuspendedException.class, () ->
                login.execute(new LoginInput("ada@lightway.cm", "SecuriteRoutiere2026!", "corr", "10.0.0.1")));
    }

    @Test
    void rotatesRefreshTokenAndRevokesEntireFamilyOnReuse() {
        var loggedIn = login.execute(new LoginInput("ada@lightway.cm", "SecuriteRoutiere2026!", "corr", "10.0.0.1"));
        String firstRefresh = loggedIn.tokens().refreshToken();

        clock.advance(Duration.ofMinutes(5));
        var refreshed = refreshToken.execute(new RefreshTokenInput(firstRefresh));
        String secondRefresh = refreshed.tokens().refreshToken();
        assertNotEquals(firstRefresh, secondRefresh);

        assertThrows(RefreshTokenReuseException.class, () ->
                refreshToken.execute(new RefreshTokenInput(firstRefresh)));

        assertThrows(RefreshTokenReuseException.class, () ->
                refreshToken.execute(new RefreshTokenInput(secondRefresh)));
    }

    @Test
    void rejectsExpiredRefreshTokenAndSupportsLogout() {
        var loggedIn = login.execute(new LoginInput("ada@lightway.cm", "SecuriteRoutiere2026!", "corr", "10.0.0.1"));
        String token = loggedIn.tokens().refreshToken();

        logout.execute(new LogoutInput(token));
        assertThrows(RefreshTokenReuseException.class, () ->
                refreshToken.execute(new RefreshTokenInput(token)));

        var secondLogin = login.execute(new LoginInput("ada@lightway.cm", "SecuriteRoutiere2026!", "corr", "10.0.0.1"));
        clock.advance(Duration.ofDays(15));
        assertThrows(InvalidRefreshTokenException.class, () ->
                refreshToken.execute(new RefreshTokenInput(secondLogin.tokens().refreshToken())));
    }
}
