package cm.lightway.navigation_service.scoring.domain.entities;

/**
 * Statistiques d'excès de vitesse agrégées par tranche horaire.
 * Tranches de 6h : 0-6h, 6-12h, 12-18h, 18-24h.
 */
public record SpeedingStatsByTimeSlot(
        String timeSlot,
        long totalSpeedingEvents,
        long totalTripsInSlot,
        double speedingRate
) {
    public static final String SLOT_00_06 = "00h-06h";
    public static final String SLOT_06_12 = "06h-12h";
    public static final String SLOT_12_18 = "12h-18h";
    public static final String SLOT_18_24 = "18h-24h";
}
