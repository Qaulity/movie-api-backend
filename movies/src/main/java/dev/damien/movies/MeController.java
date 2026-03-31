package dev.damien.movies;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

// Returns info about the currently authenticated user - useful for frontend to verify auth state
@RestController
public class MeController {
    // GET /me - returns the user's ID and granted authorities (roles) from the JWT
    @GetMapping("/me")
    public Map<String,Object> me() {
        // SecurityContextHolder stores the Authentication object set by JwtAuthFilter
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return Map.of("userId", auth.getName(), "authorities", auth.getAuthorities());
    }
}
