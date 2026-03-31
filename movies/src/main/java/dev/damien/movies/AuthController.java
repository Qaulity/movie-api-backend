package dev.damien.movies;

import dev.damien.movies.User.User;
import dev.damien.movies.User.UserRepository;
import dev.damien.movies.Security.PasswordService;
import dev.damien.movies.Security.JwtService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

// Handles public authentication endpoints - no JWT required
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class AuthController {
    private final UserRepository users;
    private final PasswordService passwords;
    private final JwtService jwt;

    // Constructor injection - Spring autowires these dependencies
    public AuthController(UserRepository users, PasswordService passwords, JwtService jwt) {
        this.users = users; this.passwords = passwords; this.jwt = jwt;
    }

    // Java record - immutable DTO for deserializing login/register request bodies
    record Creds(String email, String password) {}

    // GET /auth/test - simple health check to verify the auth service is running
    @GetMapping("/test")
    public Map<String,Object> test(){
        return Map.of("status", "ok");
    }

    // POST /auth/register - creates a new user with a BCrypt-hashed password
    @PostMapping("/register")
    public Map<String,Object> register(@RequestBody Creds c){
        System.out.println("REGISTER ENDPOINT HIT with: " + c.email());
        if (c.email() == null || c.password() == null) return Map.of("error","email & password required");
        if (users.findByEmail(c.email()).isPresent()) return Map.of("error","email exists");
        var u = new User();
        u.setEmail(c.email());
        u.setPasswordHash(passwords.hash(c.password())); // Hash password with BCrypt before storing
        // u.setRole("ADMIN"); // only if you want to seed an admin
        users.save(u); // Persist to MongoDB "users" collection
        return Map.of("ok", true, "id", u.getId());
    }

    // POST /auth/login - validates credentials, returns a signed JWT access token
    @PostMapping("/login")
    public Map<String,Object> login(@RequestBody Creds c){
        var u = users.findByEmail(c.email()).orElse(null);
        // Verify user exists and password matches the stored BCrypt hash
        if (u == null || !passwords.check(c.password(), u.getPasswordHash()))
            return Map.of("error","bad credentials");
        // Issue JWT with user ID as subject, plus email and role claims
        String access = jwt.issue(u.getId(), u.getEmail(), u.getRole());
        return Map.of("access", access);
    }
}
