package com.lpa.authentication_service.service;

import com.lpa.authentication_service.service.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
  * Unit tests for {@link JwtService}
  */
@SpringJUnitConfig(classes = JwtService.class)
@TestPropertySource(properties = "JWT_SECRET_FILE=src/test/resources/jwt-secret-mock.txt")
class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    private final UserDetails user = User.withUsername("test")
            .password("test123")
            .build();

    /**
      * Testing JWT token generation
      */
    @Test
    void generateToken_mustReturnJwtToken() {
        String jwtToken = jwtService.generateToken(user);
        assertNotNull(jwtToken);
    }

    /**
      * Testing JWT token generation with extra claims
      */
    @Test
    void generateTokenWithExtraClaims_mustReturnJwtToken() {
        Map<String, Object> extraClaims = Map.of(
                "roles", List.of("ROLE_ADMIN")
        );
        String jwtToken = jwtService.generateToken(extraClaims, user);
        assertNotNull(jwtToken);
        List<String> roles = jwtService.extractClaim(jwtToken, claims ->
                ((List<?>) claims.get("roles")).stream()
                        .map(String::valueOf)
                        .toList()
        );
        assertNotNull(roles);
        assertTrue(roles.contains("ROLE_ADMIN"), "ROLE_ADMIN must be contained in roles");
    }

    /**
      * Testing JWT token generation and username extraction
      */
    @Test
    void extractUsername_mustReturnUsernameInTheJwtToken() {
        String jwtToken = jwtService.generateToken(user);
        assertNotNull(jwtToken);
        String username = jwtService.extractUsername(jwtToken);
        assertEquals(user.getUsername(), username);
    }

    /**
      * Tests whether JWT token is valid
      */
    @Test
    void checkToken_mustReturnTrueIsTokenIsValid() {
        String jwtToken = jwtService.generateToken(user);
        assertNotNull(jwtToken);
        boolean tokenIsValid = jwtService.isTokenValid(jwtToken, user);
        assertTrue(tokenIsValid);
    }
}
