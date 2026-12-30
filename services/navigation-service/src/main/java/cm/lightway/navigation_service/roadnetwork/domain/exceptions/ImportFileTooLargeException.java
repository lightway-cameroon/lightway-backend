package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public final class ImportFileTooLargeException extends DomainException {

    public ImportFileTooLargeException(long maxFileSizeBytes) {
        super("IMPORT_FILE_TOO_LARGE", "Le fichier dépasse la taille maximale de " + maxFileSizeBytes + " octets");
    }
}