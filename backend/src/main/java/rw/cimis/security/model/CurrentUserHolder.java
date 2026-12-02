package rw.cimis.security.model;

/**
 * Per-request holder for the authenticated caller.
 *
 * <p>A ThreadLocal rather than Spring Security's SecurityContextHolder, because that
 * framework is deliberately not on the classpath. The filter sets it on the way in and
 * clears it in a finally block on the way out - without that clear, a pooled request thread
 * would hand one caller's identity to the next request it serves.
 */
public final class CurrentUserHolder {

    private static final ThreadLocal<CurrentUserContext> CONTEXT = new ThreadLocal<>();

    private CurrentUserHolder() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    public static void set(final CurrentUserContext context) {
        CONTEXT.set(context);
    }

    public static CurrentUserContext get() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
