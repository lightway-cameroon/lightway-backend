package cm.lightway.utilisateurs.user.application;

import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;
import cm.lightway.utilisateurs.support.InMemoryProfilePhotoRepository;
import cm.lightway.utilisateurs.support.InMemoryUserRepository;
import cm.lightway.utilisateurs.support.RecordingEventPublisher;
import cm.lightway.utilisateurs.user.application.usecases.commands.createuser.CreateUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.createuser.CreateUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteprofilephoto.DeleteProfilePhoto;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteprofilephoto.DeleteProfilePhotoInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.suspenduser.SuspendUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.suspenduser.SuspendUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.uploadprofilephoto.UploadProfilePhoto;
import cm.lightway.utilisateurs.user.application.usecases.commands.uploadprofilephoto.UploadProfilePhotoInput;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofilephoto.GetProfilePhoto;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofilephoto.GetProfilePhotoInput;
import cm.lightway.utilisateurs.user.domain.enums.Role;
import cm.lightway.utilisateurs.user.domain.exceptions.ForbiddenOperationException;
import cm.lightway.utilisateurs.user.domain.exceptions.ProfilePhotoNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfilePhotoUseCasesTest {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x01, 0x02};

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-21T09:15:32Z"), ZoneOffset.UTC);
    private InMemoryUserRepository users;
    private InMemoryProfilePhotoRepository photos;
    private RecordingEventPublisher events;
    private CreateUser createUser;
    private UploadProfilePhoto uploadProfilePhoto;
    private DeleteProfilePhoto deleteProfilePhoto;
    private GetProfilePhoto getProfilePhoto;
    private DeleteUser deleteUser;
    private SuspendUser suspendUser;

    @BeforeEach
    void setUp() {
        users = new InMemoryUserRepository();
        photos = new InMemoryProfilePhotoRepository();
        events = new RecordingEventPublisher();
        createUser = new CreateUser(users, events, clock);
        uploadProfilePhoto = new UploadProfilePhoto(users, photos, events, clock);
        deleteProfilePhoto = new DeleteProfilePhoto(users, photos, events, clock);
        getProfilePhoto = new GetProfilePhoto(users, photos);
        deleteUser = new DeleteUser(users, photos, events, clock);
        suspendUser = new SuspendUser(users, events, clock);
    }

    @Test
    void uploadsAndReadsOwnPhoto() {
        var driver = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));

        var uploaded = uploadProfilePhoto.execute(new UploadProfilePhotoInput(
                driver.user().id(), JPEG, "corr", "10.0.0.1"));

        assertEquals("/users/" + driver.user().id() + "/photo", uploaded.user().photoUrl());
        assertTrue(events.events().stream().anyMatch(event -> "user.profile-updated".equals(event.type())));

        var photo = getProfilePhoto.execute(new GetProfilePhotoInput(driver.user().id(), driver.user().id()));
        assertEquals("image/jpeg", photo.contentType());
        assertArrayEquals(JPEG, photo.content());
    }

    @Test
    void rejectsUnsupportedPhoto() {
        var driver = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));
        assertThrows(DomainValidationException.class, () -> uploadProfilePhoto.execute(
                new UploadProfilePhotoInput(driver.user().id(), new byte[]{1, 2, 3}, null, null)));
    }

    @Test
    void suspendedAccountCannotChangePhoto() {
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));
        var driver = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));
        suspendUser.execute(new SuspendUserInput(driver.user().id(), admin.user().id(), "contrôle", null, null));

        assertThrows(ForbiddenOperationException.class, () -> uploadProfilePhoto.execute(
                new UploadProfilePhotoInput(driver.user().id(), JPEG, null, null)));
    }

    @Test
    void administratorCanReadAnotherUsersPhoto() {
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));
        var driver = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));
        uploadProfilePhoto.execute(new UploadProfilePhotoInput(driver.user().id(), JPEG, null, null));

        var photo = getProfilePhoto.execute(new GetProfilePhotoInput(admin.user().id(), driver.user().id()));
        assertEquals("image/jpeg", photo.contentType());
    }

    @Test
    void driverCannotReadAnotherUsersPhoto() {
        var first = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));
        var second = createUser.execute(new CreateUserInput("bob@lightway.cm", "Bob", null, null, null, null));
        uploadProfilePhoto.execute(new UploadProfilePhotoInput(second.user().id(), JPEG, null, null));

        assertThrows(ForbiddenOperationException.class, () -> getProfilePhoto.execute(
                new GetProfilePhotoInput(first.user().id(), second.user().id())));
    }

    @Test
    void deletingPhotoClearsProfileUrl() {
        var driver = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));
        uploadProfilePhoto.execute(new UploadProfilePhotoInput(driver.user().id(), JPEG, null, null));

        var deleted = deleteProfilePhoto.execute(new DeleteProfilePhotoInput(driver.user().id(), "corr", "10.0.0.1"));
        assertNull(deleted.user().photoUrl());
        assertThrows(ProfilePhotoNotFoundException.class, () -> getProfilePhoto.execute(
                new GetProfilePhotoInput(driver.user().id(), driver.user().id())));
    }

    @Test
    void accountDeletionRemovesPhoto() {
        var admin = createUser.execute(new CreateUserInput(
                "admin@lightway.cm", "Admin", null, Role.ADMINISTRATEUR, null, null));
        var driver = createUser.execute(new CreateUserInput("ada@lightway.cm", "Ada", null, null, null, null));
        uploadProfilePhoto.execute(new UploadProfilePhotoInput(driver.user().id(), JPEG, null, null));

        var deleted = deleteUser.execute(new DeleteUserInput(
                driver.user().id(), admin.user().id(), false, "corr", "10.0.0.9"));

        assertNull(deleted.user().photoUrl());
        assertTrue(photos.findByUserId(driver.user().id()).isEmpty());
    }
}
