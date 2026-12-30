package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public final class SegmentNotFoundException extends DomainException {

    public SegmentNotFoundException() {
        super("SEGMENT_NOT_FOUND", "Le tronçon routier demandé est introuvable");
    }
}