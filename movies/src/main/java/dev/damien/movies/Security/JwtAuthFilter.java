package dev.damien.movies.Security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// Custom filter that intercepts every HTTP request to validate JWT tokens
// Extends OncePerRequestFilter to guarantee it runs exactly once per request
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    public JwtAuthFilter(JwtService jwt){ this.jwt = jwt; }

    // Determines which requests skip JWT validation entirely
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        String method = request.getMethod();
        if ("OPTIONS".equalsIgnoreCase(method)) return true; // Skip CORS preflight requests
        if (path.startsWith("/auth/")) return true;          // Skip public auth endpoints
        if (path.startsWith("/actuator/health")) return true; // Skip health check
        return false;
    }

    // Core filter logic - extracts JWT from Authorization header, validates it, and sets SecurityContext
    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        String header = req.getHeader("Authorization");

        // No Bearer token present - let the request continue; Spring Security will 401 protected routes
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        // Extract token string after "Bearer "
        String token = header.substring(7);
        try {
            // Parse and validate the JWT - throws if signature is bad or token is expired
            var claims = jwt.parse(token).getBody();

            // Extract user ID (subject claim) from token
            String username = claims.getSubject();

            // Extract role and prefix with "ROLE_" if needed (Spring Security convention)
            String roleFromToken = (String) claims.get("role");
            String authority = roleFromToken.startsWith("ROLE_")
                    ? roleFromToken
                    : "ROLE_" + roleFromToken;

            // Create Spring Security Authentication object with user ID and granted role
            Authentication auth =
                    new UsernamePasswordAuthenticationToken(
                            username,   // principal - accessible via auth.getName()
                            null,       // credentials - not needed after authentication
                            List.of(new SimpleGrantedAuthority(authority)) // granted authorities for RBAC
                    );

            // Store auth in SecurityContext - makes it available to controllers via @Authentication or SecurityContextHolder
            SecurityContextHolder.getContext().setAuthentication(auth);
            chain.doFilter(req, res);

        } catch (Exception e) {
            // Invalid/expired token - clear any existing auth and let Spring Security handle the 401
            SecurityContextHolder.clearContext();
            chain.doFilter(req, res);
        }
    }
}
