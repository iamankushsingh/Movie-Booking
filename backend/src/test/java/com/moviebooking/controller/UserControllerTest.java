package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.ChangePasswordRequest;
import com.moviebooking.dto.LoginRequest;
import com.moviebooking.dto.RegisterRequest;
import com.moviebooking.entity.User;
import com.moviebooking.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("User Controller Tests")
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private User testUser;
    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        testUser = new User(1L, "John", "Doe", "john@example.com", "johndoe", "hashed_password", "9876543210", "USER");
        registerRequest = new RegisterRequest("John", "Doe", "john@example.com", "johndoe", "password123", "password123", "9876543210");
    }

    @Test
    @DisplayName("Should register user successfully")
    void testRegisterSuccess() {
        when(userService.register(any(RegisterRequest.class))).thenReturn(testUser);

        ResponseEntity<ApiResponse> response = userController.register(registerRequest);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("User registered successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Should handle registration failure with duplicate login ID")
    void testRegisterDuplicateLoginId() {
        when(userService.register(any(RegisterRequest.class)))
                .thenThrow(new IllegalArgumentException("Login ID already exists"));

        ResponseEntity<ApiResponse> response = userController.register(registerRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle registration failure with duplicate email")
    void testRegisterDuplicateEmail() {
        when(userService.register(any(RegisterRequest.class)))
                .thenThrow(new IllegalArgumentException("Email already exists"));

        ResponseEntity<ApiResponse> response = userController.register(registerRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle unexpected error during registration")
    void testRegisterUnexpectedError() {
        when(userService.register(any(RegisterRequest.class)))
                .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<ApiResponse> response = userController.register(registerRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should login user successfully")
    void testLoginSuccess() {
        when(userService.login(any(LoginRequest.class))).thenReturn(testUser);

        ResponseEntity<ApiResponse> response = userController.login("johndoe", "password123");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Login successful", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Should handle login with invalid credentials")
    void testLoginInvalidCredentials() {
        when(userService.login(any(LoginRequest.class)))
                .thenThrow(new IllegalArgumentException("Invalid login credentials"));

        ResponseEntity<ApiResponse> response = userController.login("johndoe", "wrongpassword");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle unexpected error during login")
    void testLoginUnexpectedError() {
        when(userService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<ApiResponse> response = userController.login("johndoe", "password123");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should initiate password reset successfully")
    void testForgotPasswordSuccess() {
        when(userService.forgotPassword("johndoe")).thenReturn(testUser);

        ResponseEntity<ApiResponse> response = userController.forgotPassword("johndoe");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle forgot password with non-existent user")
    void testForgotPasswordUserNotFound() {
        when(userService.forgotPassword("nonexistent"))
                .thenThrow(new IllegalArgumentException("User not found with login ID: nonexistent"));

        ResponseEntity<ApiResponse> response = userController.forgotPassword("nonexistent");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should change password successfully")
    void testChangePasswordSuccess() {
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest("oldpass", "newpass", "newpass");
        when(userService.changePassword(1L, "oldpass", "newpass", "newpass")).thenReturn(testUser);

        ResponseEntity<ApiResponse> response = userController.changePassword(1L, changePasswordRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle change password with incorrect current password")
    void testChangePasswordWrongCurrent() {
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest("wrongpass", "newpass", "newpass");
        when(userService.changePassword(1L, "wrongpass", "newpass", "newpass"))
                .thenThrow(new IllegalArgumentException("Current password is incorrect"));

        ResponseEntity<ApiResponse> response = userController.changePassword(1L, changePasswordRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle change password with mismatched new passwords")
    void testChangePasswordMismatch() {
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest("oldpass", "newpass", "different");
        when(userService.changePassword(1L, "oldpass", "newpass", "different"))
                .thenThrow(new IllegalArgumentException("New password and confirm password must match"));

        ResponseEntity<ApiResponse> response = userController.changePassword(1L, changePasswordRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }
}
