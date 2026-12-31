package cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments.SearchSegments;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments.SearchSegmentsInput;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses.SearchSegmentsResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/navigation/segments")
public class SearchSegmentsController {

    private final SearchSegments searchSegments;

    public SearchSegmentsController(SearchSegments searchSegments) {
        this.searchSegments = searchSegments;
    }

    @GetMapping
    public SearchSegmentsResponse search(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) RoadType roadType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return SearchSegmentsResponse.from(searchSegments.execute(
                new SearchSegmentsInput(lat, lon, name, roadType, page, size)));
    }
}