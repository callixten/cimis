package rw.cimis.security.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import lombok.RequiredArgsConstructor;
import rw.cimis.security.filter.JwtAuthFilter;
import rw.cimis.security.service.JwtService;
import rw.cimis.security.service.TokenValidationService;
import rw.cimis.security.service.ViewAsService;

/**
 * Registers the authentication filter across the whole application.
 *
 * <p>The URL pattern is {@code /*}, not {@code /api/*}. That is the point: the filter decides
 * what is public, and a path it has never heard of must reach it and be refused rather than
 * quietly bypassing it.
 */
@Configuration
@RequiredArgsConstructor
public class FilterConfig {

    private final JwtService jwtService;
    private final TokenValidationService tokenValidationService;
    private final RouteAuthorization routeAuthorization;
    private final SecurityProperties securityProperties;
    private final ViewAsService viewAsService;

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtAuthFilterRegistration() {
        final FilterRegistrationBean<JwtAuthFilter> registration = new FilterRegistrationBean<>(
                new JwtAuthFilter(jwtService, tokenValidationService, routeAuthorization, securityProperties,
                        viewAsService));
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registration.setName("jwtAuthFilter");
        return registration;
    }
}
