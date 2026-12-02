package rw.cimis.common.dto;

import java.util.List;

import org.springframework.data.domain.Page;

import lombok.Builder;
import lombok.Getter;

/**
 * Stable pagination envelope.
 *
 * <p>Spring's own {@code Page} serialises its internal structure, which changes between
 * versions and leaks {@code Pageable}/{@code Sort} detail the client has no use for. This
 * keeps the wire format ours.
 */
@Getter
@Builder
public class PageResponseDto<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    public static <T> PageResponseDto<T> from(final Page<T> page) {
        return PageResponseDto.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    /** Maps a page of entities to a page of DTOs without a second round trip. */
    public static <E, T> PageResponseDto<T> from(final Page<E> page, final java.util.function.Function<E, T> mapper) {
        return PageResponseDto.<T>builder()
                .content(page.getContent().stream().map(mapper).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
