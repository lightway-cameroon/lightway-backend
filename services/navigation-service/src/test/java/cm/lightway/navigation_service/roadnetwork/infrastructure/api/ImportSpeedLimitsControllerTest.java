package cm.lightway.navigation_service.roadnetwork.infrastructure.api;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.importspeedlimits.ImportSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.importspeedlimits.ImportSpeedLimitsOutput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportIssue;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers.ImportSpeedLimitsController;
import cm.lightway.navigation_service.shared.infrastructure.CurrentUserAccessor;
import cm.lightway.navigation_service.shared.infrastructure.GlobalExceptionHandler;
import cm.lightway.navigation_service.shared.infrastructure.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ImportSpeedLimitsController.class)
@Import({SecurityConfig.class, CurrentUserAccessor.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = "navigation.jwks-url=http://localhost/test-jwks")
class ImportSpeedLimitsControllerTest {

    private static final String ENDPOINT = "/admin/navigation/speed-limits/import";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ImportSpeedLimits importSpeedLimits;

    @Test
    void returnsUnauthorizedWithoutToken() throws Exception {
        mvc.perform(request()).andExpect(status().isUnauthorized());
    }

    @Test
    void forbidsDriverRole() throws Exception {
        mvc.perform(request().with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "CONDUCTEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_CONDUCTEUR"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void importsForAdministratorRole() throws Exception {
        when(importSpeedLimits.execute(any())).thenReturn(new ImportSpeedLimitsOutput(
                1, 1, List.of(new SpeedLimitImportIssue(2, "AUCUN_TRONCON"))));

        mvc.perform(request().with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "ADMINISTRATEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRATEUR"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(1))
                .andExpect(jsonPath("$.rejected").value(1))
                .andExpect(jsonPath("$.errors[0].ligne").value(2))
                .andExpect(jsonPath("$.errors[0].motif").value("AUCUN_TRONCON"));
    }

    private static org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder request() {
        return multipart(ENDPOINT)
                .file(new MockMultipartFile("file", "limits.csv", "text/csv", "latitude,longitude,limit_kmh".getBytes()))
                .param("format", "CSV");
    }
}