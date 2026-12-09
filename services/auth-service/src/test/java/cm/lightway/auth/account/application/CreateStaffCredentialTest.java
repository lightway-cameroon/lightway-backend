package cm.lightway.auth.account.application;

import cm.lightway.auth.account.application.usecases.commands.createstaffcredential.CreateStaffCredential;
import cm.lightway.auth.account.application.usecases.commands.createstaffcredential.CreateStaffCredentialInput;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.exceptions.EmailAlreadyUsedException;
import cm.lightway.auth.shared.domain.exception.DomainValidationException;
import cm.lightway.auth.shared.domain.exception.WeakPasswordException;
import cm.lightway.auth.support.FakePasswordHasher;
import cm.lightway.auth.support.InMemoryCredentialRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateStaffCredentialTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-21T09:15:32Z"), ZoneOffset.UTC);
    private final InMemoryCredentialRepository credentials = new InMemoryCredentialRepository();
    private final CreateStaffCredential createStaffCredential =
            new CreateStaffCredential(credentials, new FakePasswordHasher(), clock);

    @Test
    void storesAnAdministratorCredentialWithoutIssuingASession() {
        UUID userId = UUID.randomUUID();
        createStaffCredential.execute(new CreateStaffCredentialInput(
                userId, "Admin@LightWay.cm", "MotDePasseSolide1", Role.ADMINISTRATEUR));

        var stored = credentials.findByUserId(userId).orElseThrow();
        assertEquals("admin@lightway.cm", stored.email().value());
        assertEquals(Role.ADMINISTRATEUR, stored.role());
        assertEquals("hash:MotDePasseSolide1", stored.passwordHash().value());
    }

    @Test
    void refusesAnotherSuperAdministratorAndAWeakPassword() {
        UUID userId = UUID.randomUUID();
        assertThrows(DomainValidationException.class, () -> createStaffCredential.execute(new CreateStaffCredentialInput(
                userId, "root@lightway.cm", "MotDePasseSolide1", Role.SUPER_ADMINISTRATEUR)));
        assertThrows(WeakPasswordException.class, () -> createStaffCredential.execute(new CreateStaffCredentialInput(
                userId, "admin@lightway.cm", "court", Role.ADMINISTRATEUR)));
        assertTrue(credentials.findByUserId(userId).isEmpty());
    }

    @Test
    void refusesAnEmailAlreadyUsed() {
        UUID first = UUID.randomUUID();
        createStaffCredential.execute(new CreateStaffCredentialInput(
                first, "admin@lightway.cm", "MotDePasseSolide1", Role.ADMINISTRATEUR));
        assertThrows(EmailAlreadyUsedException.class, () -> createStaffCredential.execute(new CreateStaffCredentialInput(
                UUID.randomUUID(), "admin@lightway.cm", "MotDePasseSolide1", Role.ADMINISTRATEUR)));
    }
}
