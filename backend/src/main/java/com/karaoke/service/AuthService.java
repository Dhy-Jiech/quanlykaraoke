package com.karaoke.service;

import com.karaoke.dto.request.LoginRequest;
import com.karaoke.dto.request.RefreshTokenRequest;
import com.karaoke.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(String token);
}
