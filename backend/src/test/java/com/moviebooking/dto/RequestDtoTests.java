package com.moviebooking.dto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Register Request DTO Tests")
class RegisterRequestTest {

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
    }

    @Test
    @DisplayName("Should set and get loginId")
    void testLoginId() {
        String loginId = "testuser";
        registerRequest.setLoginId(loginId);
        assertEquals(loginId, registerRequest.getLoginId());
    }

    @Test
    @DisplayName("Should set and get email")
    void testEmail() {
        String email = "test@example.com";
        registerRequest.setEmail(email);
        assertEquals(email, registerRequest.getEmail());
    }

    @Test
    @DisplayName("Should set and get password")
    void testPassword() {
        String password = "password123";
        registerRequest.setPassword(password);
        assertEquals(password, registerRequest.getPassword());
    }

    @Test
    @DisplayName("Should set and get firstName")
    void testFirstName() {
        String firstName = "John";
        registerRequest.setFirstName(firstName);
        assertEquals(firstName, registerRequest.getFirstName());
    }

    @Test
    @DisplayName("Should set and get lastName")
    void testLastName() {
        String lastName = "Doe";
        registerRequest.setLastName(lastName);
        assertEquals(lastName, registerRequest.getLastName());
    }

    @Test
    @DisplayName("Should set and get contactNumber")
    void testContactNumber() {
        String contactNumber = "1234567890";
        registerRequest.setContactNumber(contactNumber);
        assertEquals(contactNumber, registerRequest.getContactNumber());
    }

    @Test
    @DisplayName("Should create RegisterRequest with all fields populated")
    void testCompleteRegistration() {
        RegisterRequest req = new RegisterRequest();
        req.setLoginId("john_doe");
        req.setEmail("john@example.com");
        req.setPassword("SecurePass123");
        req.setFirstName("John");
        req.setLastName("Doe");
        req.setContactNumber("9876543210");
        
        assertEquals("john_doe", req.getLoginId());
        assertEquals("john@example.com", req.getEmail());
        assertEquals("SecurePass123", req.getPassword());
        assertEquals("John", req.getFirstName());
        assertEquals("Doe", req.getLastName());
        assertEquals("9876543210", req.getContactNumber());
    }

    @Test
    @DisplayName("Should handle null values")
    void testNullValues() {
        assertNull(registerRequest.getLoginId());
        assertNull(registerRequest.getEmail());
        assertNull(registerRequest.getPassword());
        assertNull(registerRequest.getFirstName());
        assertNull(registerRequest.getLastName());
        assertNull(registerRequest.getContactNumber());
    }
}

@DisplayName("Login Request DTO Tests")
class LoginRequestTest {

    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
    }

    @Test
    @DisplayName("Should set and get loginId")
    void testLoginId() {
        String loginId = "testuser";
        loginRequest.setLoginId(loginId);
        assertEquals(loginId, loginRequest.getLoginId());
    }

    @Test
    @DisplayName("Should set and get password")
    void testPassword() {
        String password = "password123";
        loginRequest.setPassword(password);
        assertEquals(password, loginRequest.getPassword());
    }

    @Test
    @DisplayName("Should create complete login request")
    void testCompleteLogin() {
        LoginRequest req = new LoginRequest();
        req.setLoginId("john_doe");
        req.setPassword("SecurePass123");
        
        assertEquals("john_doe", req.getLoginId());
        assertEquals("SecurePass123", req.getPassword());
    }
}

@DisplayName("Change Password Request DTO Tests")
class ChangePasswordRequestTest {

    private ChangePasswordRequest changePasswordRequest;

    @BeforeEach
    void setUp() {
        changePasswordRequest = new ChangePasswordRequest();
    }

    @Test
    @DisplayName("Should set and get currentPassword")
    void testCurrentPassword() {
        String currentPassword = "oldpass123";
        changePasswordRequest.setCurrentPassword(currentPassword);
        assertEquals(currentPassword, changePasswordRequest.getCurrentPassword());
    }

    @Test
    @DisplayName("Should set and get newPassword")
    void testNewPassword() {
        String newPassword = "newpass123";
        changePasswordRequest.setNewPassword(newPassword);
        assertEquals(newPassword, changePasswordRequest.getNewPassword());
    }

    @Test
    @DisplayName("Should set and get confirmPassword")
    void testConfirmPassword() {
        String confirmPassword = "newpass123";
        changePasswordRequest.setConfirmPassword(confirmPassword);
        assertEquals(confirmPassword, changePasswordRequest.getConfirmPassword());
    }

    @Test
    @DisplayName("Should create complete change password request")
    void testCompleteRequest() {
        ChangePasswordRequest req = new ChangePasswordRequest();
        req.setCurrentPassword("OldPass123");
        req.setNewPassword("NewPass456");
        req.setConfirmPassword("NewPass456");
        
        assertEquals("OldPass123", req.getCurrentPassword());
        assertEquals("NewPass456", req.getNewPassword());
        assertEquals("NewPass456", req.getConfirmPassword());
    }

    @Test
    @DisplayName("Should create with constructor")
    void testConstructor() {
        ChangePasswordRequest req = new ChangePasswordRequest("current123", "new456", "new456");
        
        assertEquals("current123", req.getCurrentPassword());
        assertEquals("new456", req.getNewPassword());
        assertEquals("new456", req.getConfirmPassword());
    }
}
