package com.booknest.auth.service;

import com.booknest.auth.dto.*;

import java.util.List;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserProfileDTO getProfile(Long userId);
    AuthResponse refreshToken(String token);
    boolean validateToken(String token);
    List<UserProfileDTO> getAllUsers();
}
