package dev.damien.movies.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Configures Spring Security: defines public/protected endpoints and how authentication works
@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }


    // Defines the security filter chain, the core of Spring Security configuration
    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource())); // Enable CORS with custom config
        http.csrf(csrf -> csrf.disable()); // Disable CSRF, not needed for stateless JWT auth
        http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)); // No server-side sessions
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()   // Allow CORS preflight requests
                .requestMatchers("/auth/**").permitAll()                   // Public: login and register
                .requestMatchers("/actuator/health/**", "/actuator/health").permitAll() // Public: health check
                .requestMatchers("/admin/**").hasRole("ADMIN")            // Restricted: requires ADMIN role
                .requestMatchers("/auth/register", "/auth/login").permitAll()
                .anyRequest().authenticated()                             // Everything else requires a valid JWT
        ).addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class); // Run JWT filter before default auth
        return http.build();
    }

    // CORS configuration: controls which origins, methods, and headers are allowed
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        var c = new CorsConfiguration();
        c.setAllowedOrigins(List.of(
                "http://localhost:3000", "http://localhost:3001"
        ));

        c.setAllowedMethods(List.of("https://*.ngrok-free.dev")); // Note: this sets ngrok as allowed origin via methods (overwritten below)

        c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS")); // Allowed HTTP methods
        c.setAllowedHeaders(List.of(
                "Content-Type","Authorization","ngrok-skip-browser-warning" // Headers the client can send
        ));
        c.setAllowCredentials(true); // Allow cookies/auth headers in cross-origin requests
        var s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**", c); // Apply CORS config to all routes
        return s;
    }
}



