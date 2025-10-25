package dev.damien.movies;

import dev.damien.movies.User.User;
import dev.damien.movies.User.UserRepository;
import dev.damien.movies.Security.PasswordService;
import dev.damien.movies.Security.JwtService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class AuthController {
    private final UserRepository users;
    private final PasswordService passwords;
    private final JwtService jwt;

    public AuthController(UserRepository users, PasswordService passwords, JwtService jwt) {
        this.users = users; this.passwords = passwords; this.jwt = jwt;
    }

    record Creds(String email, String password) {}

    @GetMapping("/test")
    public Map<String,Object> test(){
        return Map.of("status", "ok");
    }

    @PostMapping("/register")
    public Map<String,Object> register(@RequestBody Creds c){
        System.out.println("REGISTER ENDPOINT HIT with: " + c.email());
        if (c.email() == null || c.password() == null) return Map.of("error","email & password required");
        if (users.findByEmail(c.email()).isPresent()) return Map.of("error","email exists");
        var u = new User();
        u.setEmail(c.email());
        u.setPasswordHash(passwords.hash(c.password()));
        // u.setRole("ADMIN"); // only if you want to seed an admin
        users.save(u);
        return Map.of("ok", true, "id", u.getId());
    }

    @PostMapping("/login")
    public Map<String,Object> login(@RequestBody Creds c){
        var u = users.findByEmail(c.email()).orElse(null);
        if (u == null || !passwords.check(c.password(), u.getPasswordHash()))
            return Map.of("error","bad credentials");
        String access = jwt.issue(u.getId(), u.getEmail(), u.getRole());
        return Map.of("access", access);
    }
}
