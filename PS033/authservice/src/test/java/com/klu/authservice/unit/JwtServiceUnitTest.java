package com.klu.authservice.unit;

import com.klu.authservice.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * =============================================================================
 * UNIT TESTING (Level 3 Metric)
 * Component: JwtService Cryptographic Logic
 * Tests token generation, signature parsing, subject extraction, and tamper detection.
 * =============================================================================
 */
@DisplayName("Unit Tests: JWT Service Token Generation and Validation")
public class JwtServiceUnitTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
    }

    @Test
    @DisplayName("Unit Test: Generate Token - Produces valid non-empty 3-part JWT")
    void testGenerateToken_Success() {
        String token = jwtService.generateToken("sriroop");

        assertThat(token).isNotNull().isNotBlank();
        String[] parts = token.split("\\.");
        assertThat(parts).hasSize(3); // Header, Payload, Signature
    }

    @Test
    @DisplayName("Unit Test: Extract Username - Recovers correct subject claim")
    void testExtractUsername_Success() {
        String token = jwtService.generateToken("sriroop");

        String username = jwtService.extractUsername(token);

        assertThat(username).isEqualTo("sriroop");
    }

    @Test
    @DisplayName("Unit Test: Tampered Token - Fails cryptographic signature verification")
    void testTamperedToken_ThrowsException() {
        String validToken = jwtService.generateToken("sriroop");
        String tamperedToken = validToken.substring(0, validToken.length() - 5) + "XXXXX";

        assertThatThrownBy(() -> jwtService.extractUsername(tamperedToken))
                .isInstanceOf(Exception.class);
    }
}
