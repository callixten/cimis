package rw.cimis.common.config;

import java.util.concurrent.TimeUnit;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Caffeine;

import rw.cimis.admin.service.SystemSettingCache;
import rw.cimis.security.service.TokenValidationService;
import rw.cimis.security.service.ViewAsScopeLookup;

/**
 * In-process caches, sized and expired per cache.
 *
 * <p>Progress figures are never cached here: they are derived from validated teaching records on
 * every read, so a validation shows up on the dashboard immediately. If national roll-ups get
 * slow, add a cache or a materialised view with an explicit eviction - never a stored percentage.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        final CaffeineCacheManager manager = new CaffeineCacheManager();
        // Short TTL: this decides whether a revoked session still works. Explicit eviction on
        // password change is the real mechanism; the TTL is the backstop.
        manager.registerCustomCache(TokenValidationService.CACHE, Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(60, TimeUnit.SECONDS)
                .build());
        // Evicted on every organisation edit; the TTL only bounds memory.
        manager.registerCustomCache(ViewAsScopeLookup.CACHE, Caffeine.newBuilder()
                .maximumSize(1_000)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .build());
        // Two rows, evicted on every settings change.
        manager.registerCustomCache(SystemSettingCache.CACHE, Caffeine.newBuilder()
                .maximumSize(10)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .build());
        return manager;
    }
}
