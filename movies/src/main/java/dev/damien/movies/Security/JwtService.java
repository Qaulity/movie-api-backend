package dev.damien.movies.Security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

// Handles JWT token creation and parsing using the JJWT library
@Service
public class JwtService {
    private final Key key;        // HMAC signing key derived from Base64 secret
    private final long ttlMinutes; // Token time-to-live from application.properties

    // @Value injects values from application.properties (jwt.access.secret, jwt.access.ttl-minutes)
    public JwtService(
            @Value("${jwt.access.secret}") String secretBase64,
            @Value("${jwt.access.ttl-minutes}") long ttlMinutes
    ) {
        // Decode the Base64 secret into raw bytes for HMAC-SHA256 signing
        byte[] keyBytes = Decoders.BASE64.decode(secretBase64.trim());
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("JWT key must be >= 32 bytes; got " + keyBytes.length);
        }
        this.key = Keys.hmacShaKeyFor(keyBytes); // Build HMAC key from decoded bytes
        this.ttlMinutes = ttlMinutes;
    }

    // Creates and signs a new JWT token with user claims
    // sub = user ID (MongoDB _id), used as the token subject
    public String issue(String sub, String email, String role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(sub)                                          // "sub" claim - identifies the user
                .addClaims(Map.of("email", email, "role", role))          // Custom claims for authorization
                .setIssuedAt(Date.from(now))                              // "iat" - when token was created
                .setExpiration(Date.from(now.plusSeconds(ttlMinutes * 60))) // "exp" - when token expires
                .signWith(key, SignatureAlgorithm.HS256)                  // Sign with HMAC-SHA256
                .compact();                                                // Serialize to compact JWT string
    }

    // Parses and validates a JWT token - throws exception if signature is invalid or token is expired
    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
    }
}
