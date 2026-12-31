package cm.lightway.navigation_service.scoring.domain.criterion;

import java.util.List;

/**
 * Contrat (d) : un critère de conduite indépendant.
 * Un critère non évalué est ignoré dans la moyenne pondérée.
 */
public interface DrivingCriterion {

    String code();

    CriterionResult evaluate(
            TripContext trip,
            List<EnrichedPosition> positions,
            CriterionParameters parameters
    );
}
