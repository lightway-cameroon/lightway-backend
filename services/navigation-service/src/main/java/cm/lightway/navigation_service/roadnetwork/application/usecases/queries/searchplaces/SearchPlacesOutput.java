package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces;

import cm.lightway.navigation_service.roadnetwork.domain.entities.Place;

import java.util.List;

public record SearchPlacesOutput(List<Place> places, boolean available, String reason) {

    public SearchPlacesOutput {
        places = List.copyOf(places);
    }
}