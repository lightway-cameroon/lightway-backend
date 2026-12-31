package cm.lightway.navigation_service.roadnetwork.infrastructure.api;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatedefaultlimit.UpdateDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatedefaultlimit.UpdateDefaultLimitOutput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.getdefaultlimits.GetDefaultLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.getdefaultlimits.GetDefaultLimitsOutput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit.ListSegmentsWithoutReliableLimit;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit.ListSegmentsWithoutReliableLimitOutput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers.DefaultLimitsController;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers.UnreliableSegmentsController;
import cm.lightway.navigation_service.shared.infrastructure.CurrentUserAccessor;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({UnreliableSegmentsController.class, DefaultLimitsController.class})
@Import({SecurityConfig.class, CurrentUserAccessor.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = "navigation.jwks-url=http://localhost/test-jwks")
class StageThreeAdminControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ListSegmentsWithoutReliableLimit listSegments;

    @MockitoBean
    private GetDefaultLimits getDefaultLimits;

    @MockitoBean
    private UpdateDefaultLimit updateDefaultLimit;

    @Test
    void returnsUnauthorizedWithoutToken() throws Exception {
        mvc.perform(get("/admin/navigation/segments/unreliable")).andExpect(status().isUnauthorized());
    }

    @Test
    void forbidsDriverRole() throws Exception {
        mvc.perform(get("/admin/navigation/default-limits").with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "CONDUCTEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_CONDUCTEUR"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void allowsAdministratorToListDefaultLimits() throws Exception {
        RoadDefaultLimit limit = new RoadDefaultLimit(
                RoadType.PRIMAIRE, 90, UUID.randomUUID(), Instant.parse("2026-12-29T20:00:00Z"));
        when(getDefaultLimits.execute(any())).thenReturn(new GetDefaultLimitsOutput(List.of(limit)));

        mvc.perform(get("/admin/navigation/default-limits").with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "ADMINISTRATEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRATEUR"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.limits[0].roadType").value("PRIMAIRE"))
                .andExpect(jsonPath("$.limits[0].limitKmh").value(90));
    }

    @Test
    void allowsAdministratorToListUnreliableSegments() throws Exception {
        when(listSegments.execute(any())).thenReturn(
                new ListSegmentsWithoutReliableLimitOutput(List.of(), 0, RoadType.PRIMAIRE, 0, 20));

        mvc.perform(get("/admin/navigation/segments/unreliable?roadType=PRIMAIRE").with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "ADMINISTRATEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRATEUR"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.roadType").value("PRIMAIRE"));
    }

    @Test
    void allowsAdministratorToUpdateDefaultLimit() throws Exception {
        UUID authorId = UUID.randomUUID();
        when(updateDefaultLimit.execute(any())).thenReturn(new UpdateDefaultLimitOutput(
                new RoadDefaultLimit(RoadType.PRIMAIRE, 100, authorId, Instant.parse("2026-12-29T20:00:00Z"))));

        mvc.perform(put("/admin/navigation/default-limits").with(jwt()
                        .jwt(token -> token.subject(authorId.toString()).claim("role", "ADMINISTRATEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRATEUR")))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"roadType":"PRIMAIRE","limitKmh":100}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roadType").value("PRIMAIRE"))
                .andExpect(jsonPath("$.limitKmh").value(100));
    }
}