package cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ImportSpeedLimitsResponse(int imported, int rejected, List<Error> errors) {

    public ImportSpeedLimitsResponse {
        errors = List.copyOf(errors);
    }

    public record Error(@JsonProperty("ligne") int line, @JsonProperty("motif") String reason) {
    }
}