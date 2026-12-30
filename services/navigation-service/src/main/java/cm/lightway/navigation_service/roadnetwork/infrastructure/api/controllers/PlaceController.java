package cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces.SearchPlaces;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces.SearchPlacesInput;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidSearchCoordinatesException;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses.PlaceResponse;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/navigation/places")
public class PlaceController {

    private final SearchPlaces searchPlaces;

    public PlaceController(SearchPlaces searchPlaces) {
        this.searchPlaces = searchPlaces;
    }

    @GetMapping
    public PlaceResponse search(
            @RequestParam("q") String query,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon) {
        if ((lat == null) != (lon == null)) {
            throw new InvalidSearchCoordinatesException("La latitude et la longitude doivent être fournies ensemble");
        }

        GeoPoint nearOrNull = lat == null ? null : GeoPoint.of(lat, lon);
        return PlaceResponse.from(searchPlaces.execute(new SearchPlacesInput(query, nearOrNull)), nearOrNull);
    }
}