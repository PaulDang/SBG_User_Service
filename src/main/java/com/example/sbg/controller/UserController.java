
package com.example.sbg.controller;

import com.example.sbg.dto.req.ChangePasswordRequest;
import com.example.sbg.dto.req.PasswordVerificationRequest;
import com.example.sbg.dto.req.UpdateUserRequest;
import com.example.sbg.dto.req.UserRequest;
import com.example.sbg.dto.res.PasswordVerificationResponse;
import com.example.sbg.dto.res.UserResponse;
import com.example.sbg.service.impl.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final static Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserServiceImpl userService;

    @GetMapping()
    public ResponseEntity<?> fetchAllUsers(){
        log.info("GET /api/users - Fetching all users");
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @PostMapping()
    public ResponseEntity<?> addNewUser(@Valid @RequestBody UserRequest request){
        log.info("POST /api/users - Creating user with email: {}", request.getEmail());
        UserResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        log.info("GET /api/users/{} - Fetching user by id", id);
        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

//    @GetMapping("/username/{username}")
    @GetMapping("/username")
    public ResponseEntity<?>getUserByUserName(@RequestParam String username){
        UserResponse userResponse = userService.getUserByUsername(username);
        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<UserResponse> getUserByUsername(@PathVariable String username) {
        log.info("GET /api/users/username/{} - Fetching user by username", username);
        UserResponse response = userService.getUserByUsername(username);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(@PathVariable String email) {
        log.info("GET /api/users/email/{} - Fetching user by email", email);
        UserResponse response = userService.getUserByEmail(email);
        return ResponseEntity.ok(response);
    }
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request) {
        log.info("PUT /api/users/{} - Updating user", id);
        UserResponse response = userService.updateUser(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Update OAuth user (called by Auth Service)
     */
    @PutMapping("/{id}/oauth")
    public ResponseEntity<UserResponse> updateOAuthUser(
            @PathVariable UUID id,
            @RequestBody UpdateUserRequest request) {
        log.info("PUT /api/users/{}/oauth - Updating OAuth user", id);
        UserResponse response = userService.updateOAuthUser(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Partial update user (PATCH)
     */
    @PatchMapping("/{id}")
    public ResponseEntity<UserResponse> patchUser(
            @PathVariable UUID id,
            @RequestBody UpdateUserRequest request) {
        log.info("PATCH /api/users/{} - Partial update user", id);
        UserResponse response = userService.updateUser(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete user
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable UUID id) {
        log.info("DELETE /api/users/{} - Deleting user", id);
        userService.deleteUser(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User deleted successfully");
        response.put("userId", id.toString());
        return ResponseEntity.ok(response);
    }

    /**
     * Verify password (called by Auth Service for login)
     */
    @PostMapping("/verify-password")
    public ResponseEntity<PasswordVerificationResponse> verifyPassword(
            @Valid @RequestBody PasswordVerificationRequest request) {
        log.info("POST /api/users/verify-password - Verifying password for email: {}", request.getEmail());
        PasswordVerificationResponse response = userService.verifyPassword(request);

        if (response.isValid()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    /**
     * Change password
     */
    @PostMapping("/{id}/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @PathVariable UUID id,
            @Valid @RequestBody ChangePasswordRequest request) {
        log.info("POST /api/users/{}/change-password - Changing password", id);
        userService.changePassword(id, request);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password changed successfully");
        return ResponseEntity.ok(response);
    }

    /**
     * Enable/Disable user
     */
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<UserResponse> toggleUserStatus(@PathVariable UUID id) {
        log.info("PATCH /api/users/{}/toggle-status - Toggling user status", id);
        UserResponse response = userService.toggleUserStatus(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Add role to user
     */
    @PostMapping("/{id}/roles/{role}")
    public ResponseEntity<UserResponse> addRole(
            @PathVariable UUID id,
            @PathVariable String role) {
        log.info("POST /api/users/{}/roles/{} - Adding role to user", id, role);
        UserResponse response = userService.addRole(id, role);
        return ResponseEntity.ok(response);
    }

    /**
     * Remove role from user
     */
    @DeleteMapping("/{id}/roles/{role}")
    public ResponseEntity<UserResponse> removeRole(
            @PathVariable UUID id,
            @PathVariable String role) {
        log.info("DELETE /api/users/{}/roles/{} - Removing role from user", id, role);
        UserResponse response = userService.removeRole(id, role);
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "user-service");
        return ResponseEntity.ok(response);
    }
}
