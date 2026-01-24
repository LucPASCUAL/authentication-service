package com.lpa.authentication_service.service;

import com.lpa.authentication_service.service.security.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringJUnitConfig(classes = JwtService.class)
@TestPropertySource(properties = "JWT_SECRET_FILE=src/test/resources/jwt-secret-mock.txt")
class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    @Test
    void generateToken_mustReturnJwtToken() {
        String token = getFakeJwtToken();
        assertNotNull(token);
        log.info("Token has been successfully generated!");
    }

    @Test
    void generateTokenWithExtraClaims_mustReturnJwtToken() {
        Map<String, Object> extraClaims = Map.of(
                "roles", List.of("ROLE_ADMIN")
        );
        String jwtToken = getFakeJwtToken(extraClaims);
        assertNotNull(jwtToken);
        List<String> roles = jwtService.extractClaim(jwtToken, claims ->
                (List<String>) claims.get("roles"));
        assertNotNull(roles);
        assertTrue(roles.contains("ROLE_ADMIN"), "ROLE_ADMIN must be contained in roles");
    }

    @Test
    void extractUsername_mustReturnUsernameInTheJwtToken() {
        log.info("Username extracted must be 'test'");
        String jwtToken = getFakeJwtToken();
        assertNotNull(jwtToken);
        String username = jwtService.extractUsername(jwtToken);
        log.info("The extracted username is '{}'", username);
        assertEquals("test", username);
    }

    private String getFakeJwtToken() {
        UserDetails user = User.withUsername("test")
                .password("test123")
                .build();
        return jwtService.generateToken(user);
    }

    private String getFakeJwtToken(Map<String, Object> extraClaims) {
        UserDetails user = User.withUsername("test")
                .password("test123")
                .build();
        return jwtService.generateToken(extraClaims, user);
    }

}
