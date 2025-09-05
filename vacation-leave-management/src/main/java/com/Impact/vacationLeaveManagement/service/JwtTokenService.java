package com.Impact.vacationLeaveManagement.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/*
 * This service is responsible for creating and validating JWT tokens used for authentication and authorization.
 * Provides methods for generating, validating, and parsing JWT tokens.
 * Handles JWT-related business logic.
 */

@Service
@Slf4j
public class JwtTokenService {
    
    @Value("${jwt.secret:myDefaultSecretKeyThatIsAtLeast32CharactersLong}")
    private String jwtSecret;
    
    @Value("${jwt.expiration:86400000}") // 24 hours in milliseconds
    private Long jwtExpirationMs;
    
    // Method to get the signing key for JWT to sign the JWT tokens
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * Generates a JWT token for a specific user.
     *
     * @param userDetails the user details for which the token is generated
     * @return the generated JWT token
     */

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", userDetails.getAuthorities()
        .stream()
        .map(GrantedAuthority::getAuthority)
        .toList());

        return createToken(claims, userDetails.getUsername());
    }

    /**
     * Generates a JWT token for a specific username.
     *
     * @param username the username for which the token is generated
     * @return the generated JWT token
     */

    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, username);
    }

    /**
     * Creates a JWT token for a specific subject with the given claims.
     *
     * @param claims the claims to include in the token
     * @param subject the subject (username) for the token
     * @return the generated JWT token
     */
    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expirationDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }
    
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    /**
     * Retrieves a specific claim from the JWT token.
     *
     * @param token the JWT token to extract the claim from
     * @param claimsResolver a function to extract the claim from the token's claims
     * @param <T> the type of the claim
     * @return the claim value, or null if not found
     */

    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }
    
    public Claims getAllClaimsFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Method to check if the JWT token is expired
    public Boolean isTokenExpired(String token) {
        try {
            final Date expiration = getExpirationDateFromToken(token);
            return expiration.before(new Date());
        } catch (Exception e) {
            log.error("Error checking token expiration: {}", e.getMessage());
            return true;
        }
    }

    /**
     * Validates the JWT token - checks if the token is valid and not expired.
     *
     * @param token the JWT token to validate
     * @return true if the token is valid, false otherwise
     */

    public Boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        } catch (Exception e) {
            log.error("JWT token validation error: {}", e.getMessage());
        }
        return false;
    }
    
    /**
     * Validates the JWT token against the user details.
     *
     * @param token the JWT token to validate
     * @param userDetails the user details to validate against
     * @return true if the token is valid for the user, false otherwise
     */

    public Boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = getUsernameFromToken(token);
            return (username != null && 
                    username.equals(userDetails.getUsername()) && 
                    !isTokenExpired(token));
        } catch (Exception e) {
            log.error("Error validating token for user: {}", e.getMessage());
            return false;
        }
    }
}