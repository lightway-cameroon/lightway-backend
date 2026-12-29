package cm.lightway.navigation_service.scoring.infrastructure.services;

import cm.lightway.navigation_service.scoring.application.ScoreEngine;
import cm.lightway.navigation_service.scoring.domain.entities.Evaluation;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

public final class TransactionalScoreEngine implements ScoreEngine {

    private final ScoreEngine delegate;
    private final TransactionTemplate transactionTemplate;

    public TransactionalScoreEngine(ScoreEngine delegate, TransactionTemplate transactionTemplate) {
        this.delegate = delegate;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public Evaluation evaluate(UUID tripId) {
        return transactionTemplate.execute(status -> delegate.evaluate(tripId));
    }

    @Override
    public Evaluation recompute(UUID tripId, UUID rulesVersionId) {
        return transactionTemplate.execute(status -> delegate.recompute(tripId, rulesVersionId));
    }
}
