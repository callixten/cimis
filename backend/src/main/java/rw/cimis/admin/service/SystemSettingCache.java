package rw.cimis.admin.service;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.admin.domain.SystemSetting;
import rw.cimis.admin.repository.SystemSettingRepository;

/**
 * The stored settings as a key/value map. Every forecast reads them, so they are cached; a
 * settings change evicts the entry. A separate bean so the cache proxy applies to its callers.
 */
@Component
@RequiredArgsConstructor
public class SystemSettingCache {

    public static final String CACHE = "systemSettings";

    private final SystemSettingRepository repository;

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CACHE, key = "'all'")
    public Map<String, String> values() {
        return repository.findAll().stream()
                .collect(Collectors.toUnmodifiableMap(SystemSetting::getKey, SystemSetting::getValue));
    }

    @CacheEvict(cacheNames = CACHE, allEntries = true)
    public void evict() {
        // Annotation-driven.
    }
}
