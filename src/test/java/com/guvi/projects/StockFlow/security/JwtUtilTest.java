package com.guvi.projects.StockFlow.security;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // Use a valid 256-bit secret (32 bytes)
        String testSecret = "mySecretKeyForJWTThatIsAtLeast32CharactersLong1234";
        long testExpiration = 3600000L; // 1 hour

        ReflectionTestUtils.setField(jwtUtil, "secret", testSecret);
        ReflectionTestUtils.setField(jwtUtil, "expiration", testExpiration);
    }

    @Test
    void generateToken_ShouldReturnNonNullToken() {
        String email = "test@example.com";
        String token = jwtUtil.generateToken(email);

        assertNotNull(token);
        assertTrue(token.split("\\.").length == 3);
    }

    @Test
    void extractEmail_ShouldReturnEmailFromToken() {
        String email = "user@domain.com";
        String token = jwtUtil.generateToken(email);

        String extractedEmail = jwtUtil.extractEmail(token);

        assertEquals(email, extractedEmail);
    }

    @Test
    void isValid_ShouldReturnTrue_WhenTokenValidAndEmailMatches() {
        String email = "valid@test.com";
        String token = jwtUtil.generateToken(email);

        boolean valid = jwtUtil.isValid(token, email);

        assertTrue(valid);
    }

    @Test
    void isValid_ShouldReturnFalse_WhenEmailDoesNotMatch() {
        String email = "original@test.com";
        String token = jwtUtil.generateToken(email);
        String wrongEmail = "wrong@test.com";

        boolean valid = jwtUtil.isValid(token, wrongEmail);

        assertFalse(valid);
    }

    @Test
    void isValid_ShouldThrowExpiredJwtException_WhenTokenExpired() throws InterruptedException {
        // Set very short expiration for this test
        ReflectionTestUtils.setField(jwtUtil, "expiration", 100L); // 100 ms

        String email = "expired@test.com";
        String token = jwtUtil.generateToken(email);

        // Wait for expiration
        Thread.sleep(200);

        // The method throws ExpiredJwtException because extractEmail is called before validation
        assertThrows(ExpiredJwtException.class, () -> jwtUtil.isValid(token, email));
    }

    @Test
    void extractEmail_ShouldThrowException_WhenTokenMalformed() {
        String malformedToken = "not.a.valid.token";

        assertThrows(Exception.class, () -> jwtUtil.extractEmail(malformedToken));
    }

    @Test
    void isValid_ShouldThrowException_WhenTokenMalformed() {
        String malformedToken = "invalid.token.structure";
        String email = "any@test.com";

        assertThrows(Exception.class, () -> jwtUtil.isValid(malformedToken, email));
    }
}