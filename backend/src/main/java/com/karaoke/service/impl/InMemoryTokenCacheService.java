package com.karaoke.service.impl;

import com.karaoke.service.TokenCacheService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;

@Service
@ConditionalOnProperty(name = "app.cache.use-redis", havingValue = "false", matchIfMissing = true)
public class InMemoryTokenCacheService implements TokenCacheService {

    private record CacheEntry(String value, long expiresAtMillis) {
        boolean isExpired() {
            return System.currentTimeMillis() > expiresAtMillis;
        }
    }

    private final ConcurrentHashMap<String, CacheEntry> refreshTokens = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, CacheEntry> blacklistedTokens = new ConcurrentHashMap<>();

    @Override
    public void saveRefreshToken(String username, String token, long expiryMs) {
        cleanupExpired(refreshTokens);
        refreshTokens.put(username, new CacheEntry(token, System.currentTimeMillis() + expiryMs));
    }

    @Override
    public String getRefreshToken(String username) {
        CacheEntry entry = refreshTokens.get(username);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired()) {
            refreshTokens.remove(username, entry);
            return null;
        }
        return entry.value();
    }

    @Override
    public void deleteRefreshToken(String username) {
        refreshTokens.remove(username);
    }

    @Override
    public void blacklistAccessToken(String token, long expiryMs) {
        cleanupExpired(blacklistedTokens);
        blacklistedTokens.put(token, new CacheEntry("1", System.currentTimeMillis() + expiryMs));
    }

    @Override
    public boolean isAccessTokenBlacklisted(String token) {
        CacheEntry entry = blacklistedTokens.get(token);
        if (entry == null) {
            return false;
        }
        if (entry.isExpired()) {
            blacklistedTokens.remove(token, entry);
            return false;
        }
        return true;
    }

    private void cleanupExpired(ConcurrentHashMap<String, CacheEntry> map) {
        long now = System.currentTimeMillis();
        map.entrySet().removeIf(e -> now > e.getValue().expiresAtMillis());
    }
}
