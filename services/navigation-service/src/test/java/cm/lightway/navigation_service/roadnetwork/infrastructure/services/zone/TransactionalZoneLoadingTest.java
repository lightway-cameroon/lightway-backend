package cm.lightway.navigation_service.roadnetwork.infrastructure.services.zone;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.EnsureZoneLoadedInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.EnsureZoneLoadedOutput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.ZoneLoading;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadZone;
import cm.lightway.navigation_service.roadnetwork.domain.entities.ZoneKey;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadZoneStatus;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ZoneRefreshFailedException;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TransactionalZoneLoadingTest {

    private static final EnsureZoneLoadedInput INPUT = new EnsureZoneLoadedInput(GeoPoint.of(3.848, 11.502));
    private static final EnsureZoneLoadedOutput OUTPUT = new EnsureZoneLoadedOutput(RoadZone.of(
            UUID.randomUUID(), ZoneKey.from(INPUT.point()), RoadZoneStatus.CHARGEE,
            Instant.parse("2026-12-28T12:00:00Z"), Instant.parse("2027-01-27T12:00:00Z"), 0));

    @Test
    void commitsAndReturnsDelegateOutput() {
        PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);
        TransactionStatus status = mock(TransactionStatus.class);
        when(transactionManager.getTransaction(any(TransactionDefinition.class))).thenReturn(status);
        ZoneLoading delegate = mock(ZoneLoading.class);
        when(delegate.execute(INPUT)).thenReturn(OUTPUT);

        EnsureZoneLoadedOutput output = loading(delegate, transactionManager).execute(INPUT);

        assertSame(OUTPUT, output);
        verify(delegate).execute(INPUT);
        verify(transactionManager).commit(status);
        verify(transactionManager, never()).rollback(any());
    }

    @Test
    void retriesOnceAfterDataIntegrityViolation() {
        PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);
        TransactionStatus firstStatus = mock(TransactionStatus.class);
        TransactionStatus secondStatus = mock(TransactionStatus.class);
        when(transactionManager.getTransaction(any(TransactionDefinition.class)))
                .thenReturn(firstStatus, secondStatus);
        ZoneLoading delegate = mock(ZoneLoading.class);
        when(delegate.execute(INPUT)).thenThrow(new DataIntegrityViolationException("duplicate zone"))
                .thenReturn(OUTPUT);

        EnsureZoneLoadedOutput output = loading(delegate, transactionManager).execute(INPUT);

        assertSame(OUTPUT, output);
        verify(delegate, times(2)).execute(INPUT);
        verify(transactionManager, times(2)).getTransaction(any(TransactionDefinition.class));
        verify(transactionManager).rollback(firstStatus);
        verify(transactionManager).commit(secondStatus);
    }

    @Test
    void rethrowsDataIntegrityViolationAfterSingleRetry() {
        PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);
        TransactionStatus firstStatus = mock(TransactionStatus.class);
        TransactionStatus secondStatus = mock(TransactionStatus.class);
        when(transactionManager.getTransaction(any(TransactionDefinition.class)))
                .thenReturn(firstStatus, secondStatus);
        DataIntegrityViolationException firstFailure = new DataIntegrityViolationException("first conflict");
        DataIntegrityViolationException secondFailure = new DataIntegrityViolationException("second conflict");
        ZoneLoading delegate = mock(ZoneLoading.class);
        when(delegate.execute(INPUT)).thenThrow(firstFailure).thenThrow(secondFailure);

        DataIntegrityViolationException thrown = assertThrows(DataIntegrityViolationException.class,
                () -> loading(delegate, transactionManager).execute(INPUT));

        assertSame(secondFailure, thrown);
        verify(delegate, times(2)).execute(INPUT);
        verify(transactionManager).rollback(firstStatus);
        verify(transactionManager).rollback(secondStatus);
        verify(transactionManager, never()).commit(any());
    }

    @Test
    void commitsFailedZoneBeforeRethrowingRefreshException() {
        PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);
        TransactionStatus status = mock(TransactionStatus.class);
        when(transactionManager.getTransaction(any(TransactionDefinition.class))).thenReturn(status);
        ZoneRefreshFailedException failure = new ZoneRefreshFailedException("source unavailable");
        ZoneLoading delegate = mock(ZoneLoading.class);
        when(delegate.execute(INPUT)).thenThrow(failure);

        ZoneRefreshFailedException thrown = assertThrows(ZoneRefreshFailedException.class,
                () -> loading(delegate, transactionManager).execute(INPUT));

        assertSame(failure, thrown);
        verify(delegate).execute(INPUT);
        verify(transactionManager).commit(status);
        verify(transactionManager, never()).rollback(any());
    }

    private static TransactionalZoneLoading loading(
            ZoneLoading delegate,
            PlatformTransactionManager transactionManager) {
        return new TransactionalZoneLoading(delegate, new TransactionTemplate(transactionManager));
    }
}
