package cm.lightway.navigation_service.scoring.application;

import cm.lightway.navigation_service.scoring.domain.entities.Evaluation;

import java.util.UUID;

/**
 * Signatures du moteur de score.
 * {@code evaluate} traite la fin de trajet dans la transaction du moteur.
 * {@code recompute} relance le calcul d'un trajet pour une version de règles.
 */
public interface ScoreEngine {

    Evaluation evaluate(UUID tripId);

    Evaluation recompute(UUID tripId, UUID rulesVersionId);
}
