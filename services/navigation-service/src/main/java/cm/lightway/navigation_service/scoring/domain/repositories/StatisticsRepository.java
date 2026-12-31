package cm.lightway.navigation_service.scoring.domain.repositories;

import cm.lightway.navigation_service.scoring.domain.entities.ScoreDistribution;
import cm.lightway.navigation_service.scoring.domain.entities.SpeedingStatsBySegment;
import cm.lightway.navigation_service.scoring.domain.entities.SpeedingStatsByTimeSlot;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository pour les statistiques agrégées.
 * Toutes les méthodes retournent des totaux anonymisés, jamais la trace d'un conducteur.
 */
public interface StatisticsRepository {

    /**
     * Distribution des scores sur une période donnée.
     * @param from début de la période (inclus)
     * @param to fin de la période (inclus)
     * @param rulesVersionId version des règles (null = toutes versions)
     * @return distribution par tranche de score
     */
    ScoreDistribution getScoreDistribution(Instant from, Instant to, UUID rulesVersionId);

    /**
     * Statistiques d'excès de vitesse par tronçon sur une période donnée.
     * @param from début de la période (inclus)
     * @param to fin de la période (inclus)
     * @param limit nombre maximum de tronçons à retourner (triés par nombre d'excès décroissant)
     * @return liste des tronçons avec leurs statistiques
     */
    List<SpeedingStatsBySegment> getSpeedingStatsBySegment(Instant from, Instant to, int limit);

    /**
     * Statistiques d'excès de vitesse par tranche horaire sur une période donnée.
     * @param from début de la période (inclus)
     * @param to fin de la période (inclus)
     * @return liste des tranches horaires avec leurs statistiques
     */
    List<SpeedingStatsByTimeSlot> getSpeedingStatsByTimeSlot(Instant from, Instant to);
}
