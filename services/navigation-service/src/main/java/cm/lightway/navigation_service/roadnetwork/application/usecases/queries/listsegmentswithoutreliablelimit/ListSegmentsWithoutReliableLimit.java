package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit;

import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidRoadDataException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.UnreliableSegmentRepository;

public final class ListSegmentsWithoutReliableLimit {

    private final UnreliableSegmentRepository segmentRepository;

    public ListSegmentsWithoutReliableLimit(UnreliableSegmentRepository segmentRepository) {
        this.segmentRepository = segmentRepository;
    }

    public ListSegmentsWithoutReliableLimitOutput execute(ListSegmentsWithoutReliableLimitInput input) {
        if (input.page() < 0 || input.size() < 1 || input.size() > 100) {
            throw new InvalidRoadDataException("La pagination doit utiliser une page positive et une taille entre 1 et 100");
        }
        return new ListSegmentsWithoutReliableLimitOutput(
                segmentRepository.findWithoutReliableLimit(input.roadType(), input.page(), input.size()),
                segmentRepository.countWithoutReliableLimit(input.roadType()),
                input.roadType(), input.page(), input.size());
    }
}