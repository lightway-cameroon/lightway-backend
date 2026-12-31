package cm.lightway.navigation_service.scoring.infrastructure.services;

import cm.lightway.navigation_service.scoring.application.ScoreEngine;
import cm.lightway.navigation_service.scoring.domain.entities.Evaluation;
import cm.lightway.navigation_service.scoring.domain.enums.EvaluationStatus;
import cm.lightway.navigation_service.trip.application.events.TripEnded;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class TripEndedScoreListener {

    private static final int MAX_ATTEMPTS = 3;

    private final ScoreEngine scoreEngine;

    public TripEndedScoreListener(ScoreEngine scoreEngine) {
        this.scoreEngine = scoreEngine;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTripEnded(TripEnded event) {
        Evaluation evaluation = scoreEngine.evaluate(event.tripId());
        while (needsRetry(evaluation)) {
            evaluation = scoreEngine.evaluate(event.tripId());
        }
    }

    private static boolean needsRetry(Evaluation evaluation) {
        return evaluation != null
                && evaluation.attempts() < MAX_ATTEMPTS
                && (evaluation.status() == EvaluationStatus.ECHEC
                || evaluation.status() == EvaluationStatus.INCOMPLET);
    }
}
