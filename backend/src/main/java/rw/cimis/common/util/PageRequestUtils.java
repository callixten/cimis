package rw.cimis.common.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/**
 * Builds a {@code PageRequest} from untrusted query parameters.
 *
 * <p>Every list endpoint goes through this. A caller asking for {@code size=100000} gets the
 * cap, not a query that scans the table and a payload that freezes the browser.
 */
public final class PageRequestUtils {

    private static final int DEFAULT_MAX_SIZE = 100;

    private PageRequestUtils() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    public static PageRequest clamped(final int page, final int size, final Sort sort) {
        return PageRequest.of(Math.max(page, 0), clampSize(size, DEFAULT_MAX_SIZE), sort);
    }

    public static PageRequest clamped(final int page, final int size, final int maxSize, final Sort sort) {
        return PageRequest.of(Math.max(page, 0), clampSize(size, maxSize), sort);
    }

    public static PageRequest unsortedClamped(final int page, final int size) {
        return PageRequest.of(Math.max(page, 0), clampSize(size, DEFAULT_MAX_SIZE));
    }

    private static int clampSize(final int size, final int maxSize) {
        if (size < 1) {
            return 1;
        }
        return Math.min(size, maxSize);
    }
}
