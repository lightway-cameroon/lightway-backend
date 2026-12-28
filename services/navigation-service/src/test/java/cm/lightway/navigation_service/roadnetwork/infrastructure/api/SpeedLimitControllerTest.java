package cm.lightway.navigation_service.roadnetwork.infrastructure.api;

import cm.lightway.navigation_service.roadnetwork.domain.exceptions.BatchTooLargeException;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers.SpeedLimitController;
import cm.lightway.navigation_service.shared.application.SpeedLimitLookup;
import cm.lightway.navigation_service.shared.domain.enums.Coverage;
import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;
import cm.lightway.navigation_service.shared.infrastructure.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SpeedLimitControllerTest {

    @Test
    void returnsLimitResponseAsJson() throws Exception {
        SpeedLimitLookup lookup = points -> new SpeedLimitLookup.Result(
                List.of(new SpeedLimitLookup.Limit(50, LimitSource.ADMIN, Reliability.ELEVEE,
                        "segment-id", "PRIMAIRE")),
                Coverage.COMPLETE);

        mvc(lookup).perform(post("/navigation/speed-limits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"points":[{"latitude":3.848,"longitude":11.502,"headingDeg":90}]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coverage").value("COMPLETE"))
                .andExpect(jsonPath("$.limits.length()").value(1))
                .andExpect(jsonPath("$.limits[0].limitKmh").value(50))
                .andExpect(jsonPath("$.limits[0].source").value("ADMIN"))
                .andExpect(jsonPath("$.limits[0].reliability").value("ELEVEE"))
                .andExpect(jsonPath("$.limits[0].segmentId").value("segment-id"))
                .andExpect(jsonPath("$.limits[0].roadType").value("PRIMAIRE"));
    }

    @Test
    void returnsBadRequestForInvalidLatitude() throws Exception {
        mvc(points -> new SpeedLimitLookup.Result(List.of(), Coverage.PARTIELLE))
                .perform(post("/navigation/speed-limits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"points":[{"latitude":91,"longitude":11.502}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_POINT"));
    }

    @Test
    void returnsBadRequestWhenPointListIsEmpty() throws Exception {
        MockMvc mvc = mvc(points -> new SpeedLimitLookup.Result(List.of(), Coverage.PARTIELLE));
        mvc.perform(post("/navigation/speed-limits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"points\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        mvc.perform(post("/navigation/speed-limits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsBadRequestForMoreThanFiveHundredPoints() throws Exception {
        SpeedLimitLookup lookup = points -> {
            if (points.size() > SpeedLimitLookup.MAX_BATCH) {
                throw new BatchTooLargeException(points.size(), SpeedLimitLookup.MAX_BATCH);
            }
            return new SpeedLimitLookup.Result(List.of(), Coverage.COMPLETE);
        };
        String point = "{\"latitude\":3.848,\"longitude\":11.502}";
        String body = "{\"points\":[" + String.join(",", Collections.nCopies(501, point)) + "]}";

        mvc(lookup).perform(post("/navigation/speed-limits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BATCH_TOO_LARGE"));
    }

    private static MockMvc mvc(SpeedLimitLookup lookup) {
        return MockMvcBuilders.standaloneSetup(new SpeedLimitController(lookup))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }
}
