package cm.lightway.navigation_service.roadnetwork.infrastructure.services.zone;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.EnsureZoneLoadedInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.EnsureZoneLoadedOutput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.ZoneLoading;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ZoneRefreshFailedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.atomic.AtomicReference;

public final class TransactionalZoneLoading implements ZoneLoading {

    private final ZoneLoading delegate;
    private final TransactionTemplate transactionTemplate;

    public TransactionalZoneLoading(ZoneLoading delegate, TransactionTemplate transactionTemplate) {
        this.delegate = delegate;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public EnsureZoneLoadedOutput execute(EnsureZoneLoadedInput input) {
        try {
            return executeInTransaction(input);
        } catch (DataIntegrityViolationException exception) {
            return executeInTransaction(input);
        }
    }

    private EnsureZoneLoadedOutput executeInTransaction(EnsureZoneLoadedInput input) {
        AtomicReference<ZoneRefreshFailedException> refreshFailure = new AtomicReference<>();
        EnsureZoneLoadedOutput output = transactionTemplate.execute(status -> {
            try {
                return delegate.execute(input);
            } catch (ZoneRefreshFailedException exception) {
                refreshFailure.set(exception);
                return null;
            }
        });

        if (refreshFailure.get() != null) {
            throw refreshFailure.get();
        }
        return output;
    }
}