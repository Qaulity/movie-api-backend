package dev.damien.movies.Security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordService {
    private final BCryptPasswordEncoder enc = new BCryptPasswordEncoder(12);
    public String hash(String raw) { return enc.encode(raw); }
    public boolean check(String raw, String hash) { return enc.matches(raw, hash); }
}