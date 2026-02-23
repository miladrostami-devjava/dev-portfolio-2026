package com.portfolio.configuration.security;



import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
@Slf4j
public class JwtUtils {

    @Value("${portfolio.app.jwtSecret}")
    private String jwtSecret;

    @Value("${portfolio.app.jwtExpirationMs}")
    private long jwtExpirationMs;

    /**
     * Generates JWT token from authentication principal.
     * @param authentication the authentication object
     * @return generated JWT string
     */
    public String generateJwtToken(Authentication authentication) {
        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();
        return Jwts.builder()
                .setSubject(userPrincipal.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(new Date().getTime() + jwtExpirationMs))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extracts username (subject) from a valid JWT token.
     *
     * @param token the JWT token string
     * @return the username extracted from the subject claim
     * @throws JwtException if token is invalid or cannot be parsed
     */
    public String getUserNameFromJwtToken(String token) {
        try {
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);

            return jws.getPayload().getSubject();
        } catch (JwtException e) {
            log.error("Failed to extract username from JWT: {}", e.getMessage());
            throw e; // یا می‌توانید exception سفارشی throw کنید
        }
    }

    /**
     * Validates the JWT token by verifying signature, expiration, format, etc.
     *
     * @param authToken the JWT token to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validateJwtToken(String authToken) {
        try {
            // Only validation is performed (signature + expiration + format)
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(authToken);

            return true;
        } catch (SignatureException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token structure: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token has expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token uses unsupported format: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT token is empty or invalid: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during JWT validation: {}", e.getMessage());
        }

        return false;
    }
    /**
     * Gets the signing key from secret.
     *
     * @return HMAC signing key
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Returns the configured JWT expiration time in milliseconds.
     * @return expiration time in ms
     */
    public long getExpirationTime2() {
        return jwtExpirationMs;
    }
    /**
     * Extracts expiration time in milliseconds from the JWT token.
     * @param token the JWT token
     * @return expiration timestamp in ms since epoch
     */
    public long getExpirationTimeFromToken(String token) {
        try {
            Jws<Claims> claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return claims.getPayload().getExpiration().getTime();
        } catch (Exception e) {
            log.error("Failed to extract expiration: {}", e.getMessage());
            return 0; // یا throw exception
        }
    }
}
