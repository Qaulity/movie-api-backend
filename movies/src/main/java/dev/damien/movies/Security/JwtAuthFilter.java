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

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    public JwtAuthFilter(JwtService jwt){ this.jwt = jwt; }

    /** Skip CORS preflight and public endpoints */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        String method = request.getMethod();
        if ("OPTIONS".equalsIgnoreCase(method)) return true; // preflight
        if (path.startsWith("/auth/")) return true;                       // public auth endpoints
        if (path.startsWith("/actuator/health")) return true;             // dev health
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        String header = req.getHeader("Authorization");

        // No token? Let Spring Security decide (will 401 protected routes)
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        String token = header.substring(7);
        try {
            var claims = jwt.parse(token).getBody();

            String username = claims.getSubject();

            // If your token stores "ADMIN", we add ROLE_ here:
            String roleFromToken = (String) claims.get("role");
            String authority = roleFromToken.startsWith("ROLE_")
                    ? roleFromToken
                    : "ROLE_" + roleFromToken;

            Authentication auth =
                    new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            List.of(new SimpleGrantedAuthority(authority))
                    );

            SecurityContextHolder.getContext().setAuthentication(auth);
            chain.doFilter(req, res);

        } catch (Exception e) {
            // Invalid or expired token: clear context and proceed;
            // Spring will return 401 if endpoint requires auth
            SecurityContextHolder.clearContext();
            chain.doFilter(req, res);
        }
    }
}
