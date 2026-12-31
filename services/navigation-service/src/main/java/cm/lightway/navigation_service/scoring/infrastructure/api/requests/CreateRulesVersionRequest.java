package cm.lightway.navigation_service.scoring.infrastructure.api.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

public record CreateRulesVersionRequest(
        @NotEmpty @Valid List<CriterionRequest> criteria
) {
    public record CriterionRequest(
            @NotNull @Size(min = 1, max = 64) String criterionCode,
            @NotNull Boolean enabled,
            @NotNull @Positive Double weight,
            Map<String, Object> parameters
    ) {
    }
}
