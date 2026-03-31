package dev.damien.movies.Security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

// Wraps BCrypt hashing so the algorithm and strength can be changed in one place
@Service
public class PasswordService {
    // BCrypt with strength 12 (2^12 = 4096 iterations), balances security vs performance
    private final BCryptPasswordEncoder enc = new BCryptPasswordEncoder(12);

    // Hash a raw password, returns a unique salted BCrypt hash each time
    public String hash(String raw) { return enc.encode(raw); }

    // Verify a raw password against a stored BCrypt hash, returns true if they match
    public boolean check(String raw, String hash) { return enc.matches(raw, hash); }
}
