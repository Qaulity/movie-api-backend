package dev.damien.movies;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class MeController {
    @GetMapping("/me")
    public Map<String,Object> me() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return Map.of("userId", auth.getName(), "authorities", auth.getAuthorities());
    }
}
