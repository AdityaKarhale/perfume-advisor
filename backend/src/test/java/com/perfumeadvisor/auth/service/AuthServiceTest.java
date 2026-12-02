package com.perfumeadvisor.auth.service;

import com.perfumeadvisor.auth.dto.RegisterRequest;
import com.perfumeadvisor.auth.dto.UserResponse;
import com.perfumeadvisor.auth.exception.DuplicateEmailException;
import com.perfumeadvisor.user.User;
import com.perfumeadvisor.user.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("register encodes password and creates user when email is available")
    void registerSuccess() {
        RegisterRequest request = new RegisterRequest("alice@example.com", "strongPass123");
        User savedUser = new User("alice@example.com", "{bcrypt}encoded-hash");

        when(userService.findByEmail("alice@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("strongPass123")).thenReturn("{bcrypt}encoded-hash");
        when(userService.createUser("alice@example.com", "{bcrypt}encoded-hash")).thenReturn(savedUser);

        UserResponse response = authService.register(request);

        assertThat(response.email()).isEqualTo("alice@example.com");
        verify(passwordEncoder).encode("strongPass123");
        verify(userService).createUser("alice@example.com", "{bcrypt}encoded-hash");
    }

    @Test
    @DisplayName("register throws DuplicateEmailException when email already exists")
    void registerDuplicateEmailThrows() {
        RegisterRequest request = new RegisterRequest("alice@example.com", "strongPass123");
        when(userService.findByEmail("alice@example.com"))
                .thenReturn(Optional.of(new User("alice@example.com", "existing-hash")));

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateEmailException.class);

        verify(passwordEncoder, never()).encode(org.mockito.ArgumentMatchers.anyString());
        verify(userService, never()).createUser(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }
}
