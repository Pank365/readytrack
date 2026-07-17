package com.pinkham.readytrack.service;

import com.pinkham.readytrack.dto.LoginRequest;
import com.pinkham.readytrack.dto.LoginResponse;
import com.pinkham.readytrack.model.User;
import com.pinkham.readytrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuditService auditService;

    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (BadCredentialsException ex) {
            // Log the failed attempt WITHOUT leaking whether the username exists -
            // avoids user-enumeration while still giving us an audit trail.
            auditService.record(request.username(), "LOGIN_FAILURE", "User", null, "Invalid credentials");
            throw ex;
        }

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        String token = jwtService.generateToken(
                user.getUsername(),
                Map.of("role", user.getRole().name())
        );

        auditService.record(user.getUsername(), "LOGIN_SUCCESS", "User", user.getId().toString(), null);

        return new LoginResponse(token, user.getUsername(), user.getRole().name());
    }
}
