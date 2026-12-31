package cm.lightway.navigation_service.roadnetwork.infrastructure.api;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments.SearchSegments;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments.SearchSegmentsOutput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers.SearchSegmentsController;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.infrastructure.GlobalExceptionHandler;
import cm.lightway.navigation_service.shared.infrastructure.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SearchSegmentsController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = "navigation.jwks-url=http://localhost/test-jwks")
class SearchSegmentsControllerTest {

    private static final String ENDPOINT = "/admin/navigation/segments";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SearchSegments searchSegments;

    @Test
    void returnsUnauthorizedWithoutToken() throws Exception {
        mvc.perform(get(ENDPOINT).param("name", "route"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void forbidsDriverRole() throws Exception {
        mvc.perform(get(ENDPOINT).param("name", "route").with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "CONDUCTEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_CONDUCTEUR"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void returnsSearchResultsForAdministrator() throws Exception {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        RoadSegment segment = new RoadSegment(id, UUID.randomUUID(), 1001L,
                List.of(GeoPoint.of(3.848, 11.502), GeoPoint.of(3.849, 11.503)),
                RoadType.PRIMAIRE, "Route Centrale", true, 50, Instant.parse("2026-12-30T00:00:00Z"));
        when(searchSegments.execute(any())).thenReturn(new SearchSegmentsOutput(
                List.of(new SearchSegmentsOutput.SearchSegment(segment, 70, 12.5)), 1, 0, 5, true));

        mvc.perform(get(ENDPOINT).param("lat", "3.848").param("lon", "11.502").with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "ADMINISTRATEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRATEUR"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.segments.length()").value(1))
                .andExpect(jsonPath("$.segments[0].id").value(id.toString()))
                .andExpect(jsonPath("$.segments[0].osmWayId").value(1001))
                .andExpect(jsonPath("$.segments[0].name").value("Route Centrale"))
                .andExpect(jsonPath("$.segments[0].roadType").value("PRIMAIRE"))
                .andExpect(jsonPath("$.segments[0].oneWay").value(true))
                .andExpect(jsonPath("$.segments[0].osmLimitKmh").value(50))
                .andExpect(jsonPath("$.segments[0].activeOverrideKmh").value(70))
                .andExpect(jsonPath("$.segments[0].geometry[0].latitude").value(3.848))
                .andExpect(jsonPath("$.segments[0].geometry[0].longitude").value(11.502))
                .andExpect(jsonPath("$.segments[0].distanceM").value(12.5))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5));
    }
}