package cm.lightway.auth.account.infrastructure;

import cm.lightway.auth.account.application.usecases.commands.deletecredential.DeleteCredential;
import cm.lightway.auth.account.application.usecases.commands.syncaccountstatus.SyncAccountStatus;
import cm.lightway.auth.account.domain.entities.Credential;
import cm.lightway.auth.account.domain.enums.AccountStatus;
import cm.lightway.auth.account.domain.enums.Role;
import cm.lightway.auth.account.domain.valueobjects.PasswordHash;
import cm.lightway.auth.account.infrastructure.services.messaging.UserEventsConsumer;
import cm.lightway.auth.session.application.services.SessionTokenService;
import cm.lightway.auth.shared.domain.valueobjects.Email;
import cm.lightway.auth.shared.infrastructure.messaging.IntegrationEnvelope;
import cm.lightway.auth.shared.infrastructure.messaging.ProcessedEventJpaRepository;
import cm.lightway.auth.support.FakeJwtSigner;
import cm.lightway.auth.support.InMemoryCredentialRepository;
import cm.lightway.auth.support.InMemoryRefreshTokenRepository;
import cm.lightway.auth.support.MutableClock;
import cm.lightway.auth.support.SequentialTokenGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserEventsConsumerTest {

    private MutableClock clock;
    private InMemoryCredentialRepository credentials;
    private InMemoryRefreshTokenRepository refreshTokens;
    private SessionTokenService tokenService;
    private ProcessedEventJpaRepository processedEvents;
    private UserEventsConsumer consumer;
    private UUID userId;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-11-21T09:15:32Z"));
        credentials = new InMemoryCredentialRepository();
        refreshTokens = new InMemoryRefreshTokenRepository();
        tokenService = new SessionTokenService(
                refreshTokens, new FakeJwtSigner(), new SequentialTokenGenerator(), clock);
        processedEvents = mock(ProcessedEventJpaRepository.class);
        consumer = new UserEventsConsumer(
                new SyncAccountStatus(credentials, tokenService, clock),
                new DeleteCredential(credentials, tokenService, clock),
                processedEvents,
                clock
        );

        userId = UUID.randomUUID();
        credentials.save(Credential.create(
                userId,
                Email.of("ada@lightway.cm"),
                PasswordHash.of("hash:secret"),
                Role.CONDUCTEUR,
                clock.instant()
        ));
        tokenService.issueFor(userId, "CONDUCTEUR");
    }

    @Test
    void suspendsCredentialAndIsIdempotentOnDuplicateEvent() {
        UUID eventId = UUID.randomUUID();
        IntegrationEnvelope envelope = new IntegrationEnvelope(
                eventId,
                "user.status-changed",
                1,
                clock.instant().plusSeconds(10),
                "corr-1",
                "utilisateurs-service",
                Map.of("userId", userId.toString(), "oldStatus", "ACTIF", "newStatus", "SUSPENDU")
        );

        when(processedEvents.existsById(eventId)).thenReturn(false).thenReturn(true);

        consumer.onMessage(envelope);
        consumer.onMessage(envelope);

        assertEquals(AccountStatus.SUSPENDU, credentials.findByUserId(userId).orElseThrow().status());
        assertTrue(refreshTokens.all().values().stream().allMatch(token -> token.isRevoked()));
        verify(processedEvents).save(any());
    }

    @Test
    void deletesCredentialOnUserDeletedEvent() {
        UUID eventId = UUID.randomUUID();
        IntegrationEnvelope envelope = new IntegrationEnvelope(
                eventId,
                "user.deleted",
                1,
                clock.instant().plusSeconds(10),
                "corr-2",
                "utilisateurs-service",
                Map.of("userId", userId.toString(), "cause", "ADMIN")
        );
        when(processedEvents.existsById(eventId)).thenReturn(false);

        consumer.onMessage(envelope);

        assertTrue(credentials.findByUserId(userId).isEmpty());
        assertTrue(refreshTokens.all().values().stream().allMatch(token -> token.isRevoked()));
    }

    @Test
    void sendsInvalidEnvelopeToDeadLetterQueue() {
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> consumer.onMessage(null));
        verify(processedEvents, never()).save(any());
    }
}
