package com.karaoke.service.impl;

import com.karaoke.service.TokenCacheService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.cache.use-redis", havingValue = "false", matchIfMissing = true)
public class InMemoryTokenCacheService implements TokenCacheService {

    private final CacheManager cacheManager;

    public InMemoryTokenCacheService(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    @Override
    public void saveRefreshToken(String username, String token, long expiryMs) {
        Cache cache = cacheManager.getCache("refreshTokens");
        if (cache != null) {
            cache.put(username, token);
        }
    }

    @Override
    public String getRefreshToken(String username) {
        Cache cache = cacheManager.getCache("refreshTokens");
        return cache != null ? cache.get(username, String.class) : null;
    }

    @Override
    public void deleteRefreshToken(String username) {
        Cache cache = cacheManager.getCache("refreshTokens");
        if (cache != null) {
            cache.evict(username);
        }
    }

    @Override
    public void blacklistAccessToken(String token, long expiryMs) {
        Cache cache = cacheManager.getCache("blacklistedTokens");
        if (cache != null) {
            cache.put(token, "1");
        }
    }

    @Override
    public boolean isAccessTokenBlacklisted(String token) {
        Cache cache = cacheManager.getCache("blacklistedTokens");
        return cache != null && cache.get(token) != null;
    }
}
