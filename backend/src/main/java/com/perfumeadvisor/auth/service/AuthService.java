package com.perfumeadvisor.auth.service;

import com.perfumeadvisor.auth.dto.LoginRequest;
import com.perfumeadvisor.auth.dto.RegisterRequest;
import com.perfumeadvisor.auth.dto.UserResponse;
import com.perfumeadvisor.auth.exception.DuplicateEmailException;
import com.perfumeadvisor.auth.exception.InvalidCredentialsException;
import com.perfumeadvisor.user.User;
import com.perfumeadvisor.user.service.UserService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Handles authentication workflows: registration, login, and current-user lookup.
 */
@Service
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserService userService,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userService.findByEmail(request.email()).isPresent()) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        String passwordHash = passwordEncoder.encode(request.password());
        try {
            User savedUser = userService.createUser(request.email(), passwordHash);
            return UserResponse.from(savedUser);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateEmailException("An account with this email already exists");
        }
    }

    @Transactional(readOnly = true)
    public LoginResult login(LoginRequest request) {
        User user = userService.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user);
        return new LoginResult(UserResponse.from(user), token);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UUID userId) {
        User user = userService.findById(userId)
                .orElseThrow(InvalidCredentialsException::new);
        return UserResponse.from(user);
    }

    public record LoginResult(UserResponse user, String token) {
    }
}
