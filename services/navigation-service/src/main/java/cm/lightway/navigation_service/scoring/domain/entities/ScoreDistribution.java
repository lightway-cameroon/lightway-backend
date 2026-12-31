package cm.lightway.navigation_service.scoring.domain.entities;

import java.util.Map;

/**
 * Distribution des scores par tranche.
 * Utilisée pour les statistiques agrégées (C-6).
 */
public record ScoreDistribution(
        long totalEvaluations,
        double averageScore,
        Map<String, Long> scoreRanges
) {
    /**
     * Tranches de score standard : 0-20, 21-40, 41-60, 61-80, 81-100
     */
    public static final String RANGE_0_20 = "0-20";
    public static final String RANGE_21_40 = "21-40";
    public static final String RANGE_41_60 = "41-60";
    public static final String RANGE_61_80 = "61-80";
    public static final String RANGE_81_100 = "81-100";
}
