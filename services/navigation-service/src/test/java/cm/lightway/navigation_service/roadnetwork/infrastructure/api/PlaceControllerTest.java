package cm.lightway.navigation_service.roadnetwork.infrastructure.api;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces.SearchPlaces;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces.SearchPlacesOutput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.Place;
import cm.lightway.navigation_service.roadnetwork.domain.enums.PlaceType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidSearchTextException;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers.PlaceController;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlaceController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = "navigation.jwks-url=http://localhost/test-jwks")
class PlaceControllerTest {

    private static final String ENDPOINT = "/navigation/places";
    private static final UUID PLACE_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final Instant NOW = Instant.parse("2026-12-30T00:00:00Z");

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SearchPlaces searchPlaces;

    @Test
    void returnsUnauthorizedWithoutToken() throws Exception {
        mvc.perform(get(ENDPOINT).param("q", "centre"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allowsAdministratorRole() throws Exception {
        when(searchPlaces.execute(any())).thenReturn(new SearchPlacesOutput(List.of(), true, null));

        mvc.perform(get(ENDPOINT).param("q", "centre").with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "ADMINISTRATEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRATEUR"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void forbidsAdministratorRoleOnSpeedLimitLookup() throws Exception {
        mvc.perform(post("/navigation/speed-limits").with(jwt()
                        .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "ADMINISTRATEUR"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRATEUR"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void returnsPlacesForDriverRole() throws Exception {
        when(searchPlaces.execute(any())).thenReturn(new SearchPlacesOutput(
                List.of(place()), true, null));

        mvc.perform(get(ENDPOINT)
                        .param("q", "centre")
                        .param("lat", "3.848")
                        .param("lon", "11.502")
                        .with(driverToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.places.length()").value(1))
                .andExpect(jsonPath("$.places[0].id").value(PLACE_ID.toString()))
                .andExpect(jsonPath("$.places[0].osmType").value("node"))
                .andExpect(jsonPath("$.places[0].osmId").value(123L))
                .andExpect(jsonPath("$.places[0].name").value("Centre"))
                .andExpect(jsonPath("$.places[0].address").value("Rue Centrale"))
                .andExpect(jsonPath("$.places[0].type").value("VILLE"))
                .andExpect(jsonPath("$.places[0].latitude").value(3.848))
                .andExpect(jsonPath("$.places[0].longitude").value(11.502))
                .andExpect(jsonPath("$.places[0].distanceM").value(0.0));
        verify(searchPlaces).execute(any());
    }

    @Test
    void omitsDistanceWhenCoordinatesAreAbsent() throws Exception {
        when(searchPlaces.execute(any())).thenReturn(new SearchPlacesOutput(List.of(place()), false, "SOURCE_INDISPONIBLE"));

        mvc.perform(get(ENDPOINT).param("q", "centre").with(driverToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.places[0].distanceM").doesNotExist());
    }

    @Test
    void returnsBadRequestForShortSearchText() throws Exception {
        when(searchPlaces.execute(any())).thenThrow(new InvalidSearchTextException(
                "Le texte de recherche doit contenir au moins 3 caractères"));

        mvc.perform(get(ENDPOINT).param("q", "ab").with(driverToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_SEARCH_TEXT"));
    }

    @Test
    void returnsBadRequestWhenOnlyOneCoordinateIsProvided() throws Exception {
        mvc.perform(get(ENDPOINT).param("q", "centre").param("lat", "3.848").with(driverToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_SEARCH_COORDINATES"));
    }

    @Test
    void returnsBadRequestForOutOfRangeLatitude() throws Exception {
        mvc.perform(get(ENDPOINT)
                        .param("q", "centre")
                        .param("lat", "91")
                        .param("lon", "11.502")
                        .with(driverToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_POINT"));
    }

    @Test
    void returnsBadRequestForOutOfRangeLongitude() throws Exception {
        mvc.perform(get(ENDPOINT)
                        .param("q", "centre")
                        .param("lat", "3.848")
                        .param("lon", "181")
                        .with(driverToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_POINT"));
    }

    private static Place place() {
        return new Place(
                PLACE_ID,
                "node",
                123,
                "Centre",
                "Rue Centrale",
                PlaceType.VILLE,
                cm.lightway.navigation_service.shared.domain.entities.GeoPoint.of(3.848, 11.502),
                NOW.minusSeconds(1),
                NOW.plusSeconds(60));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor driverToken() {
        return jwt()
                .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", "CONDUCTEUR"))
                .authorities(new SimpleGrantedAuthority("ROLE_CONDUCTEUR"));
    }
}