package org.example.Security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.entity.User;
import org.example.repository.UserRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(JWTAuthenticationFilter.class);

    private final JwtService jwtService;
    private final UserRepository userRepository;
    public JWTAuthenticationFilter(JwtService jwtService, UserRepository userRepository){
        this.jwtService=jwtService;
        this.userRepository=userRepository;
    }
    @Override
    protected  void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        String authHeader =request.getHeader("Authorization");
        if(authHeader==null || !authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request,response);
            return;
        }
        String token = authHeader.substring(7);
        try{
            String email=jwtService.extractEmail(token);
            if(email!=null && SecurityContextHolder.getContext().getAuthentication()==null){
                User user=userRepository.findByEmail(email).orElse(null);
                if(user!=null){
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user,null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    logger.debug("Authenticated request for user id={} and email={}", user.getId(), email);
                } else {
                    logger.warn("JWT subject does not belong to an existing user: {}", email);
                }
            }
        }catch(Exception exception){
            logger.warn("JWT validation failed: {}", exception.getMessage());
        }
        filterChain.doFilter(request,response);
    }

}
