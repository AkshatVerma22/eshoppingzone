package com.eshoppingzone.user.service;

import com.eshoppingzone.user.dto.*;
import com.eshoppingzone.user.entity.User;

import java.util.List;

public interface UserService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse getProfile(String email);

    UserResponse updateProfile(String email, UpdateProfileRequest request);

    List<UserResponse> getAllUsers();

    User findByEmail(String email);
}

