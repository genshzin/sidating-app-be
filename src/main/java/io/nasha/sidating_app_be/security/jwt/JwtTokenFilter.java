package io.nasha.sidating_app_be.security.jwt;


import java.io.IOException;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
 
 
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
 
@Component
public class JwtTokenFilter extends OncePerRequestFilter{
    @Autowired
    private JwtUtils jwtUtils;
 
    private static final Logger logger = LoggerFactory.getLogger(JwtTokenFilter.class);
 
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException{
        try{
            String jwt = parseJwt(request);
            String requestURI = request.getRequestURI();
            String method = request.getMethod();
            
            logger.info("🔍 BE2 JWT Filter - Processing request: {} {}", method, requestURI);
            logger.info("🔍 BE2 JWT Filter - Token present: {}", jwt != null ? "YES (length: " + jwt.length() + ")" : "NO");
            
            if(jwt != null && jwtUtils.validateJwtToken(jwt)){
                String username = jwtUtils.getUserNameFromJwtToken(jwt);
                String role = jwtUtils.getRoleFromJwtToken(jwt);
                
                logger.info("✅ BE2 JWT Filter - Token valid, username: {}, role: {}", username, role);
                
                // For BE2, we don't need to load user from database
                // We create a simple UserDetails from JWT claims
                UserDetails userDetails = createUserDetailsFromJWT(username, role);
                
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
 
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                logger.info("✅ BE2 JWT Filter - Authentication set for user: {}", username);
            } else if (jwt != null) {
                logger.error("❌ BE2 JWT Filter - Token validation failed for request: {} {}", method, requestURI);
                logger.error("❌ BE2 JWT Filter - Token (first 20 chars): {}", jwt.length() > 20 ? jwt.substring(0, 20) + "..." : jwt);
            }
        }catch(Exception e){
            logger.error("❌ BE2 JWT Filter - Cannot set user authentication: {}", e.getMessage());
            logger.error("❌ BE2 JWT Filter - Exception details: ", e);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        filterChain.doFilter(request, response);
    }
    
    private UserDetails createUserDetailsFromJWT(String username, String role) {
        // Create a simple UserDetails implementation for BE2
        // We don't need password since we're not doing authentication here
        return org.springframework.security.core.userdetails.User.builder()
            .username(username)
            .password("") // Empty password since we don't authenticate in BE2
            .roles(role != null ? role : "User")
            .build();
    }
 
    private String parseJwt(HttpServletRequest request){
        String headerAuth = request.getHeader("Authorization");
 
        if(StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")){
            return headerAuth.substring(7);
        }
        return null;
    }
}