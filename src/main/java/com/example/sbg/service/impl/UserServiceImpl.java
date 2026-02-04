package com.example.sbg.service.impl;

import com.example.sbg.dto.req.ChangePasswordRequest;
import com.example.sbg.dto.req.PasswordVerificationRequest;
import com.example.sbg.dto.req.UpdateUserRequest;
import com.example.sbg.dto.req.UserRequest;
import com.example.sbg.dto.res.PasswordVerificationResponse;
import com.example.sbg.dto.res.UserResponse;
import com.example.sbg.exception.InvalidPasswordException;
import com.example.sbg.exception.UserAlreadyExistsException;
import com.example.sbg.exception.UserNotFoundException;
import com.example.sbg.mapper.UserMapper;
import com.example.sbg.entity.User;
import com.example.sbg.repository.UserRepository;
import com.example.sbg.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final static Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse createUser(UserRequest request) {
        log.info("Creating new user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())){
            throw new UserAlreadyExistsException("User already registered under email " + request.getEmail());
        }
        if (userRepository.existsByUsername(request.getUsername())){
            throw new UserAlreadyExistsException("Username already taken: " + request.getUsername());
        }
        User user = userMapper.toEntity(request);

//        set password encoded
        user.setPassword(passwordEncoder.encode(request.getPassword()));

//        set roles for users
        user.getRoles().add("ROLE_USER");

        User savedUser = userRepository.save(user);

        log.info("User created successfully with id: {}", savedUser.getUserId());
        return userMapper.toResponse(savedUser);
    }

    @Override
    public UserResponse getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Cannot find any User under id " + id));
        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Cannot find any User under email " + email));
        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Cannot find any User under username " + username));
        return userMapper.toResponse(user);
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
        log.info("Updating user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
                throw new UserAlreadyExistsException("Email already in use: " + request.getEmail());
            }
        }

        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsernameAndIdNot(request.getUsername(), id)) {
                throw new UserAlreadyExistsException("Username already taken: " + request.getUsername());
            }
        }

        // Update fields
        userMapper.updateEntityFromRequest(request, user);

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", updatedUser.getUserId());

        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional
    public UserResponse updateOAuthUser(UUID id, UpdateUserRequest request) {
        log.info("Updating OAuth user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Update only profile image and bio for OAuth users
        if (request.getProfileImage() != null) {
            user.setProfileImage(request.getProfileImage());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        User updatedUser = userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(UUID id) {
        log.info("Deleting user with id: {}", id);

        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
        log.info("User deleted successfully: {}", id);
    }

    @Override
    public PasswordVerificationResponse verifyPassword(PasswordVerificationRequest request) {
        try {
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new UserNotFoundException("User not found"));

            // Check if account is enabled
            if (!user.isEnabled()) {
                log.warn("Account is disabled for user: {}", request.getEmail());
                return PasswordVerificationResponse.builder()
                        .valid(false)
                        .message("Account is disabled")
                        .build();
            }

            // Check if account is locked
            if (!user.isAccountNonLocked()) {
                log.warn("Account is locked for user: {}", request.getEmail());
                return PasswordVerificationResponse.builder()
                        .valid(false)
                        .message("Account is locked")
                        .build();
            }

            boolean matches = passwordEncoder.matches(request.getPassword(), user.getPassword());
            if (matches){
                user.updateLastLogin();
                userRepository.save(user);
                log.info("Password verification successful for user: {}", request.getEmail());
                return PasswordVerificationResponse.builder()
                        .valid(true)
                        .message("Authentication successful")
                        .user(userMapper.toResponse(user))
                        .build();
            }else {
                log.warn("Invalid password for user: {}", request.getEmail());
                return PasswordVerificationResponse.builder()
                        .valid(false)
                        .message("Invalid credentials")
                        .build();
            }

        }catch (UserNotFoundException e) {
            log.warn("User not found during password verification: {}", request.getEmail());
            return PasswordVerificationResponse.builder()
                    .valid(false)
                    .message("Invalid credentials")
                    .build();
        }
    }

    @Override
    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        log.info("Changing password for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())){
            throw new InvalidPasswordException("Current password is incorrect");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())){
            throw new InvalidPasswordException("New password and confirmation do not match");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new InvalidPasswordException("New password must be different from current password");
        }

        // update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        log.info("Password changed successfully for user: {}", userId);
    }

    @Override
    @Transactional
    public UserResponse toggleUserStatus(UUID id) {
        log.info("Toggling user status for id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        user.setEnabled(!user.isEnabled());
        User updatedUser = userRepository.save(user);

        log.info("User status toggled. User {} is now {}", id, updatedUser.isEnabled() ? "enabled" : "disabled");
        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional
    public UserResponse addRole(UUID userId, String role) {
        log.info("Adding role {} to user {}", role, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        user.getRoles().add(roleWithPrefix);

        // update roles
        User updatedUser  = userRepository.save(user);
        log.info("Role added successfully");
        return userMapper.toResponse(updatedUser );
    }

    @Override
    @Transactional
    public UserResponse removeRole(UUID userId, String role) {
        log.info("Removing role {} from user {}", role, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        // Ensure role has ROLE_ prefix
        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;

        // Don't allow removing the last role
        if (user.getRoles().size() <= 1) {
            throw new InvalidPasswordException("Cannot remove the last role from user");
        }

        user.getRoles().remove(roleWithPrefix);

        User updatedUser = userRepository.save(user);
        log.info("Role removed successfully");

        return userMapper.toResponse(updatedUser);
    }
}
