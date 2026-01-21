package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.ChangePasswordRequest;
import com.moviebooking.dto.LoginRequest;
import com.moviebooking.dto.RegisterRequest;
import com.moviebooking.entity.User;
import com.moviebooking.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1.0/moviebooking")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest request) {
        try {
            logger.info("Registering new user with loginId: {}", request.getLoginId());
            User user = userService.register(request);
            logger.info("User registered successfully: {}", user.getLoginId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("User registered successfully", user));
        } catch (IllegalArgumentException e) {
            logger.error("Registration failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error during registration", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred during registration: " + e.getMessage()));
        }
    }

    @GetMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestParam String loginId, @RequestParam String password) {
        try {
            logger.info("Login attempt for user: {}", loginId);
            LoginRequest request = new LoginRequest(loginId, password);
            User user = userService.login(request);
            logger.info("Login successful for user: {} with role: {}", loginId, user.getRole());
            return ResponseEntity.ok(ApiResponse.success("Login successful", user));
        } catch (IllegalArgumentException e) {
            logger.error("Login failed for user {}: {}", loginId, e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error during login", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred during login: " + e.getMessage()));
        }
    }

    @GetMapping("/{username}/forgot")
    public ResponseEntity<ApiResponse> forgotPassword(@PathVariable String username) {
        try {
            logger.info("Password reset request for user: {}", username);
            User user = userService.forgotPassword(username);
            logger.info("Password reset initiated for user: {}", username);
            return ResponseEntity.ok(ApiResponse.success("Password reset initiated for user: " + username, user));
        } catch (IllegalArgumentException e) {
            logger.error("Password reset failed for user {}: {}", username, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error during password reset", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred: " + e.getMessage()));
        }
    }

    @PutMapping("/{userId}/change-password")
    public ResponseEntity<ApiResponse> changePassword(@PathVariable Long userId, @Valid @RequestBody ChangePasswordRequest request) {
        try {
            logger.info("Password change request for user: {}", userId);
            User user = userService.changePassword(userId, request.getCurrentPassword(), 
                    request.getNewPassword(), request.getConfirmPassword());
            logger.info("Password changed successfully for user: {}", userId);
            return ResponseEntity.ok(ApiResponse.success("Password changed successfully", user));
        } catch (IllegalArgumentException e) {
            logger.error("Password change failed for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error during password change", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred: " + e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> getUser(@PathVariable Long userId) {
        try {
            logger.info("Fetching user details for userId: {}", userId);
            User user = userService.getUserById(userId);
            logger.info("User found: {}", user.getLoginId());
            return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
        } catch (IllegalArgumentException e) {
            logger.error("User not found for userId {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error fetching user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred: " + e.getMessage()));
        }
    }
}
