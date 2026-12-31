package cm.lightway.navigation_service.roadnetwork.infrastructure.api.controllers;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit.ListSegmentsWithoutReliableLimit;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit.ListSegmentsWithoutReliableLimitInput;
import cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses.UnreliableSegmentsResponse;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/navigation/segments/unreliable")
public class UnreliableSegmentsController {

    private final ListSegmentsWithoutReliableLimit listSegments;

    public UnreliableSegmentsController(ListSegmentsWithoutReliableLimit listSegments) {
        this.listSegments = listSegments;
    }

    @GetMapping
    public UnreliableSegmentsResponse list(
            @RequestParam(required = false) RoadType roadType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return UnreliableSegmentsResponse.from(listSegments.execute(
                new ListSegmentsWithoutReliableLimitInput(roadType, page, size)));
    }
}