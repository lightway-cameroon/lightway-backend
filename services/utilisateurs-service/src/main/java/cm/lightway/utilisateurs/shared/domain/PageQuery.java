package cm.lightway.utilisateurs.shared.domain;

import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;

public record PageQuery(int page, int size) {

    public static final int MAX_SIZE = 100;

    public PageQuery {
        if (page < 0) {
            throw new DomainValidationException("Le numéro de page doit être positif ou nul");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new DomainValidationException("La taille de page doit être comprise entre 1 et " + MAX_SIZE);
        }
    }
}
