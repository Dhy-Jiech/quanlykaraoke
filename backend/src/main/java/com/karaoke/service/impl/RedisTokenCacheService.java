package com.karaoke.service.impl;

import com.karaoke.service.TokenCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
@ConditionalOnProperty(name = "app.cache.use-redis", havingValue = "true")
@RequiredArgsConstructor
public class RedisTokenCacheService implements TokenCacheService {

    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public void saveRefreshToken(String username, String token, long expiryMs) {
        redisTemplate.opsForValue().set("refresh:" + username, token, expiryMs, TimeUnit.MILLISECONDS);
    }

    @Override
    public String getRefreshToken(String username) {
        return redisTemplate.opsForValue().get("refresh:" + username);
    }

    @Override
    public void deleteRefreshToken(String username) {
        redisTemplate.delete("refresh:" + username);
    }

    @Override
    public void blacklistAccessToken(String token, long expiryMs) {
        redisTemplate.opsForValue().set("blacklist:" + token, "1", expiryMs, TimeUnit.MILLISECONDS);
    }

    @Override
    public boolean isAccessTokenBlacklisted(String token) {
        return Boolean.TRUE.toString().equals(redisTemplate.opsForValue().get("blacklist:" + token))
                || "1".equals(redisTemplate.opsForValue().get("blacklist:" + token));
    }
}
