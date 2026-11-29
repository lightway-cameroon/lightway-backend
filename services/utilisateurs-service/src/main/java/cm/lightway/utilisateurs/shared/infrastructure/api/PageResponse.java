package cm.lightway.utilisateurs.shared.infrastructure.api;

import cm.lightway.utilisateurs.shared.domain.PageResult;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {

    public static <T> PageResponse<T> of(PageResult<?> source, List<T> content) {
        return new PageResponse<>(content, source.page(), source.size(), source.totalElements(), source.totalPages());
    }
}
