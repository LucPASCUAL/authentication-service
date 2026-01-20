package com.lpa.authentication_service.service.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
  * Service class for generating, validating, and extracting information from JSON Web Tokens (JWTs).<br />
  * This service uses a secret key to sign JWTs with HMAC-SHA algorithms. It supports adding
  * custom claims, extracting specific claims, and validating tokens against expiration and user details.
  */
@Service
public class JwtService {

    /**
      * Base64-encoded secret key used for signing JWTs.
      */
    @Value("${JWT_SECRET_FILE}")
    private String jwtSecretFile;

    /**
      * JWT expiration time in milliseconds (1 hour).
      */
    private static final long EXPIRATION_TIME = TimeUnit.HOURS.toMillis(1);

    /**
      * Generates a JWT for the given user details without extra claims.
      *
      * @param userDetails the user details object containing username and other user information
      * @return a signed JWT as a string
      */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
      * Generates a JWT for the given user details, including additional claims.
      *
      * @param extraClaims a map containing extra claims to include in the JWT
      * @param userDetails the user details object containing username and other user information
      * @return a signed JWT as a string
      */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(getSignKey())
                .compact();
    }

    /**
      * Extracts the username (subject) from the given JWT.
      *
      * @param token the JWT string
      * @return the username stored in the JWT
      */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
      * Extracts the expiration date of the given JWT.
      *
      * @param token the JWT string
      * @return the expiration date of the JWT
      */
    private Date extractExpirationDate(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
      * Checks if the JWT is valid for the given user details.
      *
      * @param token       the JWT string
      * @param userDetails the user details to validate against
      * @return {@code true} if the token is valid and not expired; {@code false} otherwise
      */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (userDetails.getUsername().equals(username) && !isTokenExpired(token));
    }

    /**
      * Checks if the JWT has expired.
      *
      * @param token the JWT string
      * @return {@code true} if the token has expired; {@code false} otherwise
      */
    private boolean isTokenExpired(String token) {
        return extractExpirationDate(token).before(new Date());
    }

    /**
      * Extracts a specific claim from the JWT using a claims resolver function.
      *
      * @param token          the JWT string
      * @param claimsResolver a function that extracts a specific claim from the Claims object
      * @param <T>            the type of the claim to extract
      * @return the extracted claim value
      */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
      * Extracts all claims from the given JWT.
      *
      * @param token the JWT string
      * @return a Claims object containing all claims from the JWT
      */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
      * Retrieves the secret key used for signing and verifying JWTs.
      *
      * @return a {@link SecretKey} instance for HMAC signing
      */
    private SecretKey getSignKey() {
        try {
            String jwtSecret = Files.readString(Path.of(jwtSecretFile)).trim();
            byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
            return Keys.hmacShaKeyFor(keyBytes);

        } catch (IOException _) {
            throw new IllegalStateException("Unable to read JWT secret");
        }

    }
}
