package org.example.Security;

import org.example.dto.AuthResponse;
import org.example.dto.LoginRequest;
import org.example.dto.RegisterRequest;
import org.example.entity.User;
import org.example.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    public AuthResponse register(RegisterRequest request){
        logger.info("Registration attempt for email={}", request.getEmail());
        if(userRepository.existsByEmail(request.getEmail())){
            logger.warn("Registration rejected because email is already registered: {}", request.getEmail());
            throw new RuntimeException("Email already registerd");
        }
        User user=new User();
        user.setFullName(request.getFullname());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser.getEmail());
        logger.info("User registered successfully with id={} and email={}", savedUser.getId(), savedUser.getEmail());
        return new AuthResponse(
                token,
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFullName()
        );
    }
    public AuthResponse login(LoginRequest request){
        logger.info("Login attempt for email={}", request.getEmail());
        User user= userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> {
                logger.warn("Login rejected because email was not found: {}", request.getEmail());
                return new RuntimeException("Invalid email or password");
            });
        boolean passwordMatches = passwordEncoder.matches(
        request.getPassword(),user.getPassword()
        );
        if(!passwordMatches){
            logger.warn("Login rejected because password did not match for email={}", request.getEmail());
            throw new RuntimeException("Invalid email or password");
        }
        String token = jwtService.generateToken(user.getEmail());
        logger.info("Login successful for user id={} and email={}", user.getId(), user.getEmail());
        return new AuthResponse(
                token, user.getId(),
                user.getEmail(),user.getFullName()
        );
    }
}
