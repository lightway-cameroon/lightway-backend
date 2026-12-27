package cm.lightway.navigation.scoring.application;

import cm.lightway.navigation.scoring.domain.engine.EvaluationResult;
import cm.lightway.navigation.scoring.domain.engine.TripEnded;

import java.util.UUID;

/**
 * Signatures du moteur de score.
 * {@code evaluate} traite {@code TripEnded} de façon asynchrone, dans la transaction du moteur.
 * {@code recompute} relance le calcul d'un trajet pour une version de règles.
 */
public interface ScoreEngine {

    EvaluationResult evaluate(TripEnded tripEnded);

    EvaluationResult recompute(UUID tripId, UUID rulesVersionId);
}
