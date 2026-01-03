package com.example.orderplatform.service;

import com.example.orderplatform.domain.Role;
import com.example.orderplatform.domain.User;
import com.example.orderplatform.dto.auth.LoginRequest;
import com.example.orderplatform.dto.auth.LoginResponse;
import com.example.orderplatform.dto.auth.RegisterRequest;
import com.example.orderplatform.repository.UserRepository;
import com.example.orderplatform.security.CustomUserDetailsService;
import com.example.orderplatform.security.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepo,
                       PasswordEncoder passwordEncoder,
                       CustomUserDetailsService userDetailsService,
                       JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    public void register(RegisterRequest req) {
        if (userRepo.findByEmail(req.getEmail()).isPresent()) {
            throw new BadCredentialsException("Email already exists");
        }
        User user = new User();
        user.setEmail(req.getEmail());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName());
        user.setRole(req.getRole() != null ? req.getRole() : Role.USER);
        userRepo.save(user);
    }

    public LoginResponse login(LoginRequest req) {
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(req.getEmail());

        if (!passwordEncoder.matches(req.getPassword(), userDetails.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        String token = jwtUtil.generateToken(userDetails);
        Instant expiresAt = Instant.now().plusSeconds(3600);

        return new LoginResponse(token, expiresAt);
    }
}
