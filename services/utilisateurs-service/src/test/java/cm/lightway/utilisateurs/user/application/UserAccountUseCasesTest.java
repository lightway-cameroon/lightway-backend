package cm.lightway.utilisateurs.user.application;

import cm.lightway.utilisateurs.support.InMemoryUserRepository;
import cm.lightway.utilisateurs.support.RecordingEventPublisher;
import cm.lightway.utilisateurs.user.application.gateways.AdministratorCredentialGateway;
import cm.lightway.utilisateurs.user.application.usecases.commands.createadministrator.CreateAdministrator;
import cm.lightway.utilisateurs.user.application.usecases.commands.createadministrator.CreateAdministratorInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.createuser.CreateUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.createuser.CreateUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.reactivateuser.ReactivateUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.reactivateuser.ReactivateUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.suspenduser.SuspendUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.suspenduser.SuspendUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.updateprofile.UpdateProfile;
import cm.lightway.utilisateurs.user.application.usecases.commands.updateprofile.UpdateProfileInput;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofile.GetProfile;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofile.GetProfileInput;
import cm.lightway.utilisateurs.user.application.usecases.queries.listusers.ListUsers;
import cm.lightway.utilisateurs.user.application.usecases.queries.listusers.ListUsersInput;
import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;
import cm.lightway.utilisateurs.user.domain.enums.Role;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserCreated;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserDeleted;
import cm.lightway.utilisateurs.user.domain.valueobjects.Email;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserSuspended;
import cm.lightway.utilisateurs.user.domain.exceptions.AdministratorProvisioningException;
import cm.lightway.utilisateurs.user.domain.exceptions.EmailAlreadyUsedException;
import cm.lightway.utilisateurs.user.domain.exceptions.ForbiddenOperationException;
import cm.lightway.utilisateurs.user.domain.exceptions.InvalidStatusChangeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserAccountUseCasesTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-21T09:15:32Z"), ZoneOffset.UTC);
    private InMemoryUserRepository users;
    private RecordingEventPublisher events;
    private CreateUser createUser;
    private UpdateProfile updateProfile;
    private SuspendUser suspendUser;
    private ReactivateUser reactivateUser;
    private DeleteUser deleteUser;

    @BeforeEach
    void setUp() {
        users = new InMemoryUserRepository();
        events = new RecordingEventPublisher();
        createUser = new CreateUser(users, events, clock);
        updateProfile = new UpdateProfile(users, events, clock);
        suspendUser = new SuspendUser(users, events, clock);
        reactivateUser = new ReactivateUser(users, events, clock);
        deleteUser = new DeleteUser(users, events, clock);
    }

    @Test
    void createsConductorWithNormalizedEmail() {
        var output = createUser.execute(new CreateUserInput(
                "Ada@LightWay.cm", "Ada Nguetsa", "+237699001122", null, "corr-1", "127.0.0.1"));

        assertEquals("ada@lightway.cm", output.user().email());
        assertEquals("CONDUCTEUR", output.user().role());
        assertEquals("ACTIF", output.user().status());
        assertEquals(1, events.events().size());
        assertTrue(events.events().getFirst() instanceof UserCreated);
        assertEquals("user.created", events.events().getFirst().type());
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() {
        createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));
        assertThrows(EmailAlreadyUsedException.class, () -> createUser.execute(
                new CreateUserInput("ADA@lightway.cm", "Autre", null, null, null, null)));
    }

    @Test
    void updatesNameAndPhoneButNotWhenUnchanged() {
        var created = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));
        var updated = updateProfile.execute(new UpdateProfileInput(
                created.user().id(), "Ada Bakari", "699001122", "corr", "10.0.0.1"));

        assertEquals("Ada Bakari", updated.user().name());
        assertEquals("699001122", updated.user().phone());
        assertEquals("ada@lightway.cm", updated.user().email());
        assertTrue(events.events().stream().anyMatch(event -> "user.profile-updated".equals(event.type())));

        int before = events.events().size();
        updateProfile.execute(new UpdateProfileInput(created.user().id(), "Ada Bakari", "699001122", "corr", "10.0.0.1"));
        assertEquals(before, events.events().size());
    }

    @Test
    void administratorCannotSuspendHimself() {
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));

        assertThrows(ForbiddenOperationException.class, () -> suspendUser.execute(new SuspendUserInput(
                admin.user().id(), admin.user().id(), "motif", null, null)));
    }

    @Test
    void suspendsThenReactivatesAnotherAccount() {
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));
        var driver = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));

        var suspended = suspendUser.execute(new SuspendUserInput(
                driver.user().id(), admin.user().id(), "Faux signalements répétés", "corr", "10.0.0.8"));
        assertEquals("SUSPENDU", suspended.user().status());
        assertEquals("Faux signalements répétés", suspended.user().suspensionReason());
        UserSuspended event = events.events().stream()
                .filter(UserSuspended.class::isInstance)
                .map(UserSuspended.class::cast)
                .findFirst()
                .orElseThrow();
        assertEquals("ACTIF", event.oldStatus());
        assertEquals("SUSPENDU", event.newStatus());
        assertFalse(event.integrationData().containsKey("ipAddress"));

        var reactivated = reactivateUser.execute(new ReactivateUserInput(
                driver.user().id(), admin.user().id(), "corr", "10.0.0.8"));
        assertEquals("ACTIF", reactivated.user().status());
        assertNull(reactivated.user().suspensionReason());
        assertThrows(InvalidStatusChangeException.class, () -> reactivateUser.execute(new ReactivateUserInput(
                driver.user().id(), admin.user().id(), "corr", "10.0.0.8")));
    }

    @Test
    void suspendedAdministratorCannotSanction() {
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));
        var otherAdmin = createUser.execute(new CreateUserInput(
                "other@lightway.cm", "Autre", null, Role.ADMINISTRATEUR, null, null));
        var driver = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));
        suspendUser.execute(new SuspendUserInput(admin.user().id(), otherAdmin.user().id(), "contrôle", null, null));

        assertThrows(ForbiddenOperationException.class, () -> suspendUser.execute(new SuspendUserInput(
                driver.user().id(), admin.user().id(), "motif", null, null)));
    }

    @Test
    void deletionAnonymizesAndIsIrreversible() {
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));
        var driver = createUser.execute(new CreateUserInput(
                "ada@lightway.cm", "Ada Nguetsa", "+237699001122", null, null, null));

        var deleted = deleteUser.execute(new DeleteUserInput(
                driver.user().id(), admin.user().id(), false, "corr", "10.0.0.9"));

        assertEquals("SUPPRIME", deleted.user().status());
        assertEquals("Anonymise", deleted.user().name());
        assertNull(deleted.user().phone());
        assertTrue(deleted.user().email().startsWith("deleted+"));
        assertFalse(deleted.user().email().contains("ada@"));
        assertTrue(events.events().stream().anyMatch(UserDeleted.class::isInstance));
        assertThrows(InvalidStatusChangeException.class, () -> deleteUser.execute(new DeleteUserInput(
                driver.user().id(), admin.user().id(), false, "corr", "10.0.0.9")));
        assertThrows(ForbiddenOperationException.class, () -> new GetProfile(users).execute(new GetProfileInput(driver.user().id())));
    }

    @Test
    void administratorCannotDeleteHimself() {
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));
        assertThrows(ForbiddenOperationException.class, () -> deleteUser.execute(new DeleteUserInput(
                admin.user().id(), admin.user().id(), false, null, null)));
    }

    @Test
    void compensationIsIdempotentWhenTheAccountIsAlreadyGone() {
        var driver = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));
        var first = deleteUser.execute(new DeleteUserInput(driver.user().id(), null, true, "corr", null));
        var second = deleteUser.execute(new DeleteUserInput(driver.user().id(), null, true, "corr", null));

        assertTrue(first.applied());
        assertFalse(second.applied());
        assertEquals(DeleteUser.CAUSE_COMPENSATION, events.events().stream()
                .filter(UserDeleted.class::isInstance)
                .map(UserDeleted.class::cast)
                .findFirst()
                .orElseThrow()
                .cause());
    }

    @Test
    void listsUsersForAnActiveAdministrator() {
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));
        createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));

        var page = new ListUsers(users).execute(new ListUsersInput(admin.user().id(), AccountStatus.ACTIF, "ada", 0, 20));
        assertEquals(1, page.page().totalElements());
        assertEquals("ada@lightway.cm", page.page().items().getFirst().email());
    }

    @Test
    void listHidesTheSuperAdministratorAndTheCaller() {
        var superAdmin = createUser.execute(new CreateUserInput(
                "root@lightway.cm", "Root", null, Role.SUPER_ADMINISTRATEUR, null, null));
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));
        createUser.execute(new CreateUserInput(
                "other@lightway.cm", "Other", null, Role.ADMINISTRATEUR, null, null));
        createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));

        var asAdmin = new ListUsers(users).execute(new ListUsersInput(admin.user().id(), null, null, 0, 20));
        assertEquals(2, asAdmin.page().totalElements());
        assertTrue(asAdmin.page().items().stream().noneMatch(item -> item.email().equals("root@lightway.cm")));
        assertTrue(asAdmin.page().items().stream().noneMatch(item -> item.email().equals("admin@lightway.cm")));
        assertTrue(asAdmin.page().items().stream().anyMatch(item -> item.email().equals("other@lightway.cm")));
        assertTrue(asAdmin.page().items().stream().anyMatch(item -> item.email().equals("ada@lightway.cm")));

        var asSuper = new ListUsers(users).execute(new ListUsersInput(superAdmin.user().id(), null, null, 0, 20));
        assertEquals(3, asSuper.page().totalElements());
        assertTrue(asSuper.page().items().stream().noneMatch(item -> item.email().equals("root@lightway.cm")));
        assertTrue(asSuper.page().items().stream().anyMatch(item -> item.email().equals("admin@lightway.cm")));
    }

    @Test
    void onlyTheSuperAdministratorCanCreateAnAdministrator() {
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));
        var superAdmin = createUser.execute(new CreateUserInput(
                "root@lightway.cm", "Root", null, Role.SUPER_ADMINISTRATEUR, null, null));
        var gateway = new RecordingCredentialGateway();
        var createAdministrator = new CreateAdministrator(users, createUser, deleteUser, gateway);

        assertThrows(ForbiddenOperationException.class, () -> createAdministrator.execute(new CreateAdministratorInput(
                admin.user().id(), "new@lightway.cm", "Nouvel Admin", null, "MotDePasseSolide1", null, null)));
        assertNull(gateway.userId);

        var created = createAdministrator.execute(new CreateAdministratorInput(
                superAdmin.user().id(), "new@lightway.cm", "Nouvel Admin", "+237699000000", "MotDePasseSolide1", "corr", null));
        assertEquals("ADMINISTRATEUR", created.user().role());
        assertEquals("new@lightway.cm", created.user().email());
        assertEquals(created.user().id(), gateway.userId);
        assertEquals("MotDePasseSolide1", gateway.password);
    }

    @Test
    void compensatesTheProfileWhenTheAdministratorCredentialCannotBeStored() {
        var superAdmin = createUser.execute(new CreateUserInput(
                "root@lightway.cm", "Root", null, Role.SUPER_ADMINISTRATEUR, null, null));
        var gateway = new RecordingCredentialGateway();
        gateway.failure = new AdministratorProvisioningException();
        var createAdministrator = new CreateAdministrator(users, createUser, deleteUser, gateway);

        assertThrows(AdministratorProvisioningException.class, () -> createAdministrator.execute(new CreateAdministratorInput(
                superAdmin.user().id(), "new@lightway.cm", "Nouvel Admin", null, "MotDePasseSolide1", "corr", null)));
        assertTrue(users.findByEmail(new Email("new@lightway.cm")).isEmpty());
        assertTrue(events.events().stream().anyMatch(UserDeleted.class::isInstance));
    }

    private static final class RecordingCredentialGateway implements AdministratorCredentialGateway {
        private UUID userId;
        private String password;
        private RuntimeException failure;

        @Override
        public void create(UUID userId, String email, String password, String correlationId) {
            this.userId = userId;
            this.password = password;
            if (failure != null) {
                throw failure;
            }
        }
    }
}
