package com.perfumeadvisor.auth.service;

import com.perfumeadvisor.auth.dto.RegisterRequest;
import com.perfumeadvisor.auth.dto.UserResponse;
import com.perfumeadvisor.auth.exception.DuplicateEmailException;
import com.perfumeadvisor.user.User;
import com.perfumeadvisor.user.service.UserService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles authentication workflows such as user registration.
 */
@Service
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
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
            // Handles concurrent registration race conditions hitting the DB unique index
            throw new DuplicateEmailException("An account with this email already exists");
        }
    }
}
