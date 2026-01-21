package com.moviebooking.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Security Configuration Tests")
class SecurityConfigTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    @DisplayName("Should encode password successfully")
    void testPasswordEncoderEncode() {
        String rawPassword = "TestPassword@123";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
    }

    @Test
    @DisplayName("Should match correct password")
    void testPasswordEncoderMatches_Correct() {
        String rawPassword = "TestPassword@123";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        boolean matches = passwordEncoder.matches(rawPassword, encodedPassword);

        assertTrue(matches);
    }

    @Test
    @DisplayName("Should not match incorrect password")
    void testPasswordEncoderMatches_Incorrect() {
        String rawPassword = "TestPassword@123";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        String incorrectPassword = "WrongPassword@123";

        boolean matches = passwordEncoder.matches(incorrectPassword, encodedPassword);

        assertFalse(matches);
    }

    @Test
    @DisplayName("Should encode different passwords differently")
    void testPasswordEncoderDifferentPasswords() {
        String password1 = "Password@123";
        String password2 = "Password@124";

        String encoded1 = passwordEncoder.encode(password1);
        String encoded2 = passwordEncoder.encode(password2);

        assertNotEquals(encoded1, encoded2);
    }

    @Test
    @DisplayName("Should handle empty password")
    void testPasswordEncoderEmptyPassword() {
        String emptyPassword = "";
        String encodedPassword = passwordEncoder.encode(emptyPassword);

        assertNotNull(encodedPassword);
        assertTrue(passwordEncoder.matches(emptyPassword, encodedPassword));
    }

    @Test
    @DisplayName("Should handle long password")
    void testPasswordEncoderLongPassword() {
        String longPassword = "ThisIsAVeryLongPasswordWithManyCharacters@123456789";
        String encodedPassword = passwordEncoder.encode(longPassword);

        assertNotNull(encodedPassword);
        assertTrue(passwordEncoder.matches(longPassword, encodedPassword));
    }

    @Test
    @DisplayName("Should handle special characters in password")
    void testPasswordEncoderSpecialCharacters() {
        String specialPassword = "P@$$w0rd!#%&*()_+-=[]{}|;:',.<>?/\\";
        String encodedPassword = passwordEncoder.encode(specialPassword);

        assertNotNull(encodedPassword);
        assertTrue(passwordEncoder.matches(specialPassword, encodedPassword));
    }

    @Test
    @DisplayName("Should handle unicode characters in password")
    void testPasswordEncoderUnicodeCharacters() {
        String unicodePassword = "Pässwörd@123";
        String encodedPassword = passwordEncoder.encode(unicodePassword);

        assertNotNull(encodedPassword);
        assertTrue(passwordEncoder.matches(unicodePassword, encodedPassword));
    }
}
