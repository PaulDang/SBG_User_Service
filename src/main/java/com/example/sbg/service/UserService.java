package com.example.sbg.service;

import com.example.sbg.dto.req.ChangePasswordRequest;
import com.example.sbg.dto.req.PasswordVerificationRequest;
import com.example.sbg.dto.req.UpdateUserRequest;
import com.example.sbg.dto.req.UserRequest;
import com.example.sbg.dto.res.PasswordVerificationResponse;
import com.example.sbg.dto.res.UserResponse;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserResponse createUser(UserRequest request);
    UserResponse getUserById(UUID id);
    UserResponse getUserByEmail(String email);
    UserResponse getUserByUsername(String username);
    List<UserResponse> getAllUsers();
    UserResponse updateUser(UUID id, UpdateUserRequest request);
    UserResponse updateOAuthUser(UUID id, UpdateUserRequest request);
    void deleteUser(UUID id);
    PasswordVerificationResponse verifyPassword(PasswordVerificationRequest request);
    void changePassword(UUID userId, ChangePasswordRequest request);
    UserResponse toggleUserStatus(UUID id);
    UserResponse addRole(UUID userId, String role);
    UserResponse removeRole(UUID userId, String role);
}
