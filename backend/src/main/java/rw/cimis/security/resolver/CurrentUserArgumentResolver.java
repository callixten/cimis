package rw.cimis.security.resolver;

import org.springframework.core.MethodParameter;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import rw.cimis.common.exception.AuthenticationException;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.model.CurrentUserHolder;

/** Supplies the authenticated caller to any {@code @CurrentUser} controller parameter. */
@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(@NonNull final MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class)
                && CurrentUserContext.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(@NonNull final MethodParameter parameter,
            @Nullable final ModelAndViewContainer container, @NonNull final NativeWebRequest request,
            @Nullable final WebDataBinderFactory binderFactory) {
        final CurrentUserContext context = CurrentUserHolder.get();
        if (context == null) {
            // Only reachable if a handler with this parameter sits behind a public route -
            // a wiring mistake, so fail loudly rather than passing null into a service.
            throw new AuthenticationException("Authentication required");
        }
        return context;
    }
}
