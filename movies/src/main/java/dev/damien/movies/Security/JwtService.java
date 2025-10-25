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

@Service
public class JwtService {
    private final Key key;
    private final long ttlMinutes;

    public JwtService(
            @Value("${jwt.access.secret}") String secretBase64,
            @Value("${jwt.access.ttl-minutes}") long ttlMinutes
    ) {
        byte[] keyBytes = Decoders.BASE64.decode(secretBase64.trim());
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("JWT key must be >= 32 bytes; got " + keyBytes.length);
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.ttlMinutes = ttlMinutes;
    }

    public String issue(String sub, String email, String role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(sub)
                .addClaims(Map.of("email", email, "role", role))
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(ttlMinutes * 60)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
    }
}