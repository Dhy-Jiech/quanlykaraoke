package com.karaoke.service;

public interface TokenCacheService {
    void saveRefreshToken(String username, String token, long expiryMs);

    String getRefreshToken(String username);

    void deleteRefreshToken(String username);

    void blacklistAccessToken(String token, long expiryMs);

    boolean isAccessTokenBlacklisted(String token);
}
