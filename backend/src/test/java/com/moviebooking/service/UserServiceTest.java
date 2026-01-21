package com.moviebooking.service;

import com.moviebooking.dto.LoginRequest;
import com.moviebooking.dto.RegisterRequest;
import com.moviebooking.entity.User;
import com.moviebooking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setLoginId("johndoe");
        testUser.setPassword("hashedPassword123");
        testUser.setEmail("john@example.com");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
    }

    @Test
    @DisplayName("Should register user successfully")
    void testRegisterSuccess() {
        RegisterRequest request = new RegisterRequest();
        request.setLoginId("newuser");
        request.setPassword("password123");
        request.setConfirmPassword("password123");
        request.setEmail("new@example.com");
        request.setFirstName("New");
        request.setLastName("User");
        request.setContactNumber("1234567890");

        when(userRepository.existsByLoginId("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword123");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.register(request);

        assertNotNull(result);
        assertEquals("johndoe", result.getLoginId());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception for duplicate login ID")
    void testRegisterDuplicateLoginId() {
        RegisterRequest request = new RegisterRequest();
        request.setLoginId("johndoe");
        request.setPassword("password123");
        request.setConfirmPassword("password123");
        request.setEmail("new@example.com");

        when(userRepository.existsByLoginId("johndoe")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.register(request));
    }

    @Test
    @DisplayName("Should throw exception for duplicate email")
    void testRegisterDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setLoginId("newuser");
        request.setPassword("password123");
        request.setConfirmPassword("password123");
        request.setEmail("john@example.com");

        when(userRepository.existsByLoginId("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.register(request));
    }

    @Test
    @DisplayName("Should throw exception for password mismatch in registration")
    void testRegisterPasswordMismatch() {
        RegisterRequest request = new RegisterRequest();
        request.setLoginId("newuser");
        request.setPassword("password123");
        request.setConfirmPassword("differentpassword");
        request.setEmail("new@example.com");

        assertThrows(IllegalArgumentException.class, () -> userService.register(request));
    }

    @Test
    @DisplayName("Should login user successfully")
    void testLoginSuccess() {
        LoginRequest request = new LoginRequest();
        request.setLoginId("johndoe");
        request.setPassword("password123");

        when(userRepository.findByLoginId("johndoe")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "hashedPassword123")).thenReturn(true);

        User result = userService.login(request);

        assertNotNull(result);
        assertEquals("johndoe", result.getLoginId());
    }

    @Test
    @DisplayName("Should throw exception for invalid login credentials")
    void testLoginInvalidCredentials() {
        LoginRequest request = new LoginRequest();
        request.setLoginId("johndoe");
        request.setPassword("wrongpassword");

        when(userRepository.findByLoginId("johndoe")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpassword", "hashedPassword123")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> userService.login(request));
    }

    @Test
    @DisplayName("Should throw exception for non-existent user login")
    void testLoginUserNotFound() {
        LoginRequest request = new LoginRequest();
        request.setLoginId("nonexistent");
        request.setPassword("password123");

        when(userRepository.findByLoginId("nonexistent")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userService.login(request));
    }

    @Test
    @DisplayName("Should change password successfully")
    void testChangePasswordSuccess() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "hashedPassword123")).thenReturn(true);
        when(passwordEncoder.encode("newpassword123")).thenReturn("hashedNewPassword123");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.changePassword(1L, "password123", "newpassword123", "newpassword123");

        assertNotNull(result);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception for incorrect current password")
    void testChangePasswordIncorrectCurrent() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpassword", "hashedPassword123")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> 
            userService.changePassword(1L, "wrongpassword", "newpassword123", "newpassword123"));
    }

    @Test
    @DisplayName("Should throw exception for password mismatch in change")
    void testChangePasswordMismatch() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "hashedPassword123")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> 
            userService.changePassword(1L, "password123", "newpassword123", "differentpassword"));
    }

    @Test
    @DisplayName("Should throw exception for short new password")
    void testChangePasswordTooShort() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "hashedPassword123")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> 
            userService.changePassword(1L, "password123", "short", "short"));
    }

    @Test
    @DisplayName("Should throw exception for non-existent user change password")
    void testChangePasswordUserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> 
            userService.changePassword(999L, "password123", "newpassword123", "newpassword123"));
    }

    @Test
    @DisplayName("Should find user by login ID successfully")
    void testForgotPasswordSuccess() {
        when(userRepository.findByLoginId("johndoe")).thenReturn(Optional.of(testUser));

        User result = userService.forgotPassword("johndoe");

        assertNotNull(result);
        assertEquals("johndoe", result.getLoginId());
    }

    @Test
    @DisplayName("Should throw exception for non-existent user forgot password")
    void testForgotPasswordUserNotFound() {
        when(userRepository.findByLoginId("nonexistent")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userService.forgotPassword("nonexistent"));
    }
}
