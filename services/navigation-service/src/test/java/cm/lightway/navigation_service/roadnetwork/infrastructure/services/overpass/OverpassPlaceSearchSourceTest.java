package cm.lightway.navigation_service.roadnetwork.infrastructure.services.overpass;

import cm.lightway.navigation_service.roadnetwork.domain.enums.PlaceType;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverpassPlaceSearchSourceTest {

    @Test
    void buildsQueriesForCameroonAndNearbySearchesWithLimitedOutput() {
        String cameroonQuery = OverpassPlaceSearchSource.buildQuery("Douala", null);
        assertTrue(cameroonQuery.contains("area[\"ISO3166-1\"=\"CM\"][admin_level=2]->.cm;"));
        assertTrue(cameroonQuery.contains("nwr(area.cm)[\"name\"~\"Douala\",i];"));
        assertTrue(cameroonQuery.endsWith("out tags center 50;"));

        String nearbyQuery = OverpassPlaceSearchSource.buildQuery("Douala", GeoPoint.of(3.848, 11.502));
        assertTrue(nearbyQuery.contains("around:25000,3.848,11.502"));
        assertTrue(nearbyQuery.endsWith("out tags center 50;"));
    }

    @Test
    void mapsOsmTagsToFrenchPlaceTypes() {
        assertEquals(PlaceType.VILLE, OverpassPlaceSearchSource.mapType(Map.of("place", "city")));
        assertEquals(PlaceType.VILLE, OverpassPlaceSearchSource.mapType(Map.of("place", "town")));
        assertEquals(PlaceType.VILLE, OverpassPlaceSearchSource.mapType(Map.of("place", " CITY ")));
        assertEquals(PlaceType.QUARTIER, OverpassPlaceSearchSource.mapType(Map.of("place", "suburb")));
        assertEquals(PlaceType.QUARTIER, OverpassPlaceSearchSource.mapType(Map.of("place", "neighbourhood")));
        assertEquals(PlaceType.RUE, OverpassPlaceSearchSource.mapType(Map.of("highway", "residential")));
        assertEquals(PlaceType.ENTREPRISE, OverpassPlaceSearchSource.mapType(Map.of("shop", "supermarket")));
        assertEquals(PlaceType.ENTREPRISE, OverpassPlaceSearchSource.mapType(Map.of("office", "company")));
        assertEquals(PlaceType.STATION_SERVICE, OverpassPlaceSearchSource.mapType(Map.of("amenity", "fuel")));
        assertEquals(PlaceType.HOTEL, OverpassPlaceSearchSource.mapType(Map.of("tourism", "hotel")));
        assertEquals(PlaceType.HOPITAL, OverpassPlaceSearchSource.mapType(Map.of("amenity", "hospital")));
        assertEquals(PlaceType.HOPITAL, OverpassPlaceSearchSource.mapType(Map.of("amenity", "clinic")));
        assertEquals(PlaceType.POSTE_SECOURS, OverpassPlaceSearchSource.mapType(Map.of("amenity", "police")));
        assertEquals(PlaceType.POSTE_SECOURS, OverpassPlaceSearchSource.mapType(Map.of("amenity", "fire_station")));
        assertEquals(PlaceType.AIRE_REPOS, OverpassPlaceSearchSource.mapType(Map.of("highway", "rest_area")));
        assertEquals(PlaceType.PEAGE, OverpassPlaceSearchSource.mapType(Map.of("barrier", "toll_booth")));
        assertEquals(PlaceType.AUTRE, OverpassPlaceSearchSource.mapType(Map.of("amenity", "school")));
    }
}