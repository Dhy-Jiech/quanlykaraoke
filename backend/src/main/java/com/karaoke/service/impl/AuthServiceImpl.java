package com.karaoke.service.impl;

import com.karaoke.dto.request.LoginRequest;
import com.karaoke.dto.request.RefreshTokenRequest;
import com.karaoke.dto.response.AuthResponse;
import com.karaoke.dto.response.StaffResponse;
import com.karaoke.security.JwtTokenProvider;
import com.karaoke.entity.Staff;
import com.karaoke.exception.BusinessException;
import com.karaoke.repository.StaffRepository;
import com.karaoke.service.AuthService;
import com.karaoke.service.TokenCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final StaffRepository staffRepository;
    private final TokenCacheService tokenCacheService;

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        String accessToken = tokenProvider.generateAccessToken(authentication);
        String refreshToken = tokenProvider.generateRefreshToken(request.getUsername());

        // Store refresh token in Cache
        tokenCacheService.saveRefreshToken(request.getUsername(), refreshToken,
                tokenProvider.getRefreshTokenExpiration());

        Staff staff = staffRepository.findByUsername(request.getUsername()).orElseThrow();
        StaffResponse staffResponse = mapToStaffResponse(staff);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessTokenExpiration())
                .staff(staffResponse)
                .build();
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        if (!tokenProvider.validateToken(refreshToken)) {
            throw new BusinessException("INVALID_TOKEN", "Invalid or expired refresh token");
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        String storedToken = tokenCacheService.getRefreshToken(username);

        if (!refreshToken.equals(storedToken)) {
            throw new BusinessException("INVALID_TOKEN", "Refresh token has been revoked");
        }

        String newAccessToken = tokenProvider.generateAccessToken(username);
        String newRefreshToken = tokenProvider.generateRefreshToken(username);

        tokenCacheService.saveRefreshToken(username, newRefreshToken, tokenProvider.getRefreshTokenExpiration());

        Staff staff = staffRepository.findByUsername(username).orElseThrow();

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessTokenExpiration())
                .staff(mapToStaffResponse(staff))
                .build();
    }

    @Override
    public void logout(String token) {
        if (tokenProvider.validateToken(token)) {
            String username = tokenProvider.getUsernameFromToken(token);
            // Blacklist the access token
            tokenCacheService.blacklistAccessToken(token, tokenProvider.getAccessTokenExpiration());
            // Delete refresh token
            tokenCacheService.deleteRefreshToken(username);
        }
    }

    private StaffResponse mapToStaffResponse(Staff staff) {
        return StaffResponse.builder()
                .id(staff.getId())
                .username(staff.getUsername())
                .fullName(staff.getFullName())
                .phone(staff.getPhone())
                .role(staff.getRole())
                .shift(staff.getShift())
                .isActive(staff.getIsActive())
                .createdAt(staff.getCreatedAt())
                .build();
    }
}
