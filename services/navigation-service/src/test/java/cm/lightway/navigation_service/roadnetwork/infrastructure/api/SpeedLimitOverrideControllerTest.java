package cm.lightway.navigation_service.roadnetwork.infrastructure.api;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.createspeedlimitoverride.CreateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.deactivatespeedlimitoverride.DeactivateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatespeedlimitoverride.UpdateSpeedLimitOverride;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listspeedlimitoverrides.ListSpeedLimitOverrides;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listspeedlimitoverrides.ListSpeedLimitOverridesOutput;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers.SpeedLimitOverrideController;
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

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SpeedLimitOverrideController.class)
@Import({SecurityConfig.class, CurrentUserAccessor.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = "navigation.jwks-url=http://localhost/test-jwks")
class SpeedLimitOverrideControllerTest {

    private static final String ENDPOINT = "/admin/navigation/speed-limits";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CreateSpeedLimitOverride createOverride;

    @MockitoBean
    private UpdateSpeedLimitOverride updateOverride;

    @MockitoBean
    private DeactivateSpeedLimitOverride deactivateOverride;

    @MockitoBean
    private ListSpeedLimitOverrides listOverrides;

    @Test
    void returnsUnauthorizedWithoutToken() throws Exception {
        mvc.perform(get(ENDPOINT)).andExpect(status().isUnauthorized());
    }

    @Test
    void forbidsDriverRole() throws Exception {
        mvc.perform(get(ENDPOINT).with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "CONDUCTEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_CONDUCTEUR"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void allowsAdministratorRole() throws Exception {
        when(listOverrides.execute(any())).thenReturn(new ListSpeedLimitOverridesOutput(List.of(), 0, 0, 20));

        mvc.perform(get(ENDPOINT).with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "ADMINISTRATEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRATEUR"))))
                .andExpect(status().isOk());
    }
}