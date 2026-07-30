package com.gbbikers.pitshop.service;

import com.gbbikers.pitshop.dto.AuthResponse;
import com.gbbikers.pitshop.dto.LoginRequest;
import com.gbbikers.pitshop.dto.RegisterRequest;
import com.gbbikers.pitshop.entity.Role;
import com.gbbikers.pitshop.entity.User;
import com.gbbikers.pitshop.repository.UserRepository;
import com.gbbikers.pitshop.security.JwtService;
import com.gbbikers.pitshop.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.CUSTOMER)
                .build();
        user = userRepository.save(user);
        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getUsernameOrEmail())
                .orElseGet(() -> userRepository.findAll().stream()
                        .filter(u -> u.getName().equalsIgnoreCase(req.getUsernameOrEmail()))
                        .findFirst()
                        .orElseThrow(() -> new BadCredentialsException("Invalid username or password")));

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getEmail(), req.getPassword()));
        } catch (Exception e) {
            throw new BadCredentialsException("Invalid username or password");
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("name", user.getName());
        String token = jwtService.generateToken(new UserPrincipal(user), claims);

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
