package cm.lightway.auth.account.application;

import cm.lightway.auth.account.application.usecases.commands.deletecredential.DeleteCredential;
import cm.lightway.auth.account.application.usecases.commands.deletecredential.DeleteCredentialInput;
import cm.lightway.auth.account.application.usecases.commands.register.Register;
import cm.lightway.auth.account.application.usecases.commands.register.RegisterInput;
import cm.lightway.auth.account.application.usecases.commands.syncaccountstatus.SyncAccountStatus;
import cm.lightway.auth.account.application.usecases.commands.syncaccountstatus.SyncAccountStatusInput;
import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.AccountStatus;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.events.CredentialCreated;
import cm.lightway.auth.account.domain.exceptions.EmailAlreadyUsedException;
import cm.lightway.auth.account.domain.repositories.CredentialRepository;
import cm.lightway.auth.session.application.services.SessionTokenService;
import cm.lightway.auth.shared.domain.exception.WeakPasswordException;
import cm.lightway.auth.support.FakeJwtSigner;
import cm.lightway.auth.support.FakePasswordHasher;
import cm.lightway.auth.support.FakeUserDirectory;
import cm.lightway.auth.support.InMemoryCredentialRepository;
import cm.lightway.auth.support.InMemoryRefreshTokenRepository;
import cm.lightway.auth.support.MutableClock;
import cm.lightway.auth.support.RecordingEventPublisher;
import cm.lightway.auth.support.SequentialTokenGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountUseCasesTest {

    private MutableClock clock;
    private InMemoryCredentialRepository credentials;
    private InMemoryRefreshTokenRepository refreshTokens;
    private FakeUserDirectory userDirectory;
    private RecordingEventPublisher events;
    private SessionTokenService sessionTokenService;
    private Register register;
    private SyncAccountStatus syncAccountStatus;
    private DeleteCredential deleteCredential;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-11-21T09:15:32Z"));
        credentials = new InMemoryCredentialRepository();
        refreshTokens = new InMemoryRefreshTokenRepository();
        userDirectory = new FakeUserDirectory();
        events = new RecordingEventPublisher();
        sessionTokenService = new SessionTokenService(
                refreshTokens, new FakeJwtSigner(), new SequentialTokenGenerator(), clock);
        register = new Register(
                credentials, userDirectory, new FakePasswordHasher(), sessionTokenService, events, clock);
        syncAccountStatus = new SyncAccountStatus(credentials, sessionTokenService, clock);
        deleteCredential = new DeleteCredential(credentials, sessionTokenService, clock);
    }

    @Test
    void registersConductorWithNormalizedEmailAndTokens() {
        var output = register.execute(new RegisterInput(
                "Ada@LightWay.cm",
                "Ada Nguetsa",
                "+237699001122",
                "SecuriteRoutiere2026!",
                null,
                "corr-1",
                "127.0.0.1"
        ));

        assertNotNull(output.userId());
        assertEquals(900, output.tokens().expiresIn());
        Credential saved = credentials.findByEmail("ada@lightway.cm").orElseThrow();
        assertEquals(Role.CONDUCTEUR, saved.role());
        assertEquals(AccountStatus.ACTIF, saved.status());
        assertTrue(events.events().stream().anyMatch(CredentialCreated.class::isInstance));
    }

    @Test
    void rejectsWeakOrCommonPasswords() {
        assertThrows(WeakPasswordException.class, () -> register.execute(new RegisterInput(
                "ada@lightway.cm", "Ada", null, "short", null, "corr-1", null)));
        assertThrows(WeakPasswordException.class, () -> register.execute(new RegisterInput(
                "ada@lightway.cm", "Ada", null, "password123", null, "corr-1", null)));
        assertEquals(0, userDirectory.activeCount());
    }

    @Test
    void rejectsDuplicateEmail() {
        register.execute(new RegisterInput(
                "ada@lightway.cm", "Ada", null, "SecuriteRoutiere2026!", null, "corr-1", null));

        assertThrows(EmailAlreadyUsedException.class, () -> register.execute(new RegisterInput(
                "ADA@lightway.cm", "Autre", null, "SecuriteRoutiere2026!", null, "corr-2", null)));
    }

    @Test
    void compensatesUserProfileWhenCredentialPersistenceFails() {
        CredentialRepository failingRepo = new InMemoryCredentialRepository() {
            @Override
            public Credential save(Credential credential) {
                throw new IllegalStateException("Panne base auth");
            }
        };
        Register failingRegister = new Register(
                failingRepo, userDirectory, new FakePasswordHasher(), sessionTokenService, events, clock);

        assertThrows(IllegalStateException.class, () -> failingRegister.execute(new RegisterInput(
                "ada@lightway.cm", "Ada", null, "SecuriteRoutiere2026!", null, "corr-3", null)));

        assertEquals(0, userDirectory.activeCount());
        assertEquals(1, userDirectory.compensatedUserIds().size());
    }

    @Test
    void suspendsAndRevokesSessionsWhileIgnoringStaleEvents() {
        var registered = register.execute(new RegisterInput(
                "ada@lightway.cm", "Ada", null, "SecuriteRoutiere2026!", null, "corr-1", null));
        Instant createdAt = clock.instant();

        clock.advance(Duration.ofMinutes(5));
        syncAccountStatus.execute(new SyncAccountStatusInput(
                registered.userId(), AccountStatus.SUSPENDU, clock.instant()));

        Credential suspended = credentials.findByUserId(registered.userId()).orElseThrow();
        assertEquals(AccountStatus.SUSPENDU, suspended.status());
        assertTrue(refreshTokens.all().values().stream().allMatch(token -> token.isRevoked()));

        syncAccountStatus.execute(new SyncAccountStatusInput(
                registered.userId(), AccountStatus.ACTIF, createdAt.plusSeconds(10)));
        assertEquals(AccountStatus.SUSPENDU, credentials.findByUserId(registered.userId()).orElseThrow().status());
    }

    @Test
    void deletesCredentialAndRevokesTokensOnUserDeletion() {
        var registered = register.execute(new RegisterInput(
                "ada@lightway.cm", "Ada", null, "SecuriteRoutiere2026!", null, "corr-1", null));

        deleteCredential.execute(new DeleteCredentialInput(registered.userId(), clock.instant()));

        assertTrue(credentials.findByUserId(registered.userId()).isEmpty());
        assertTrue(refreshTokens.all().values().stream().allMatch(token -> token.isRevoked()));
    }
}
