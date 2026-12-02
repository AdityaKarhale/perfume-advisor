package com.perfumeadvisor.auth;

import com.perfumeadvisor.auth.dto.RegisterRequest;
import com.perfumeadvisor.auth.dto.UserResponse;
import com.perfumeadvisor.auth.service.AuthService;
import com.perfumeadvisor.user.User;
import com.perfumeadvisor.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test verifying that user registration hashes the password with
 * DelegatingPasswordEncoder (bcrypt) before persisting it to PostgreSQL.
 */
@SpringBootTest
@Testcontainers
class AuthRegistrationIntegrationTest {

    static {
        System.setProperty("user.timezone", "UTC");
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("UTC"));
    }

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("register stores a bcrypt-hashed password in PostgreSQL, never plaintext")
    void registerStoresHashedPassword() {
        String rawPassword = "mySecretPassword123";
        UserResponse response = authService.register(
                new RegisterRequest("  Alice@Example.com ", rawPassword)
        );

        User persisted = userRepository.findById(response.id()).orElseThrow();
        assertThat(persisted.getEmail()).isEqualTo("alice@example.com");
        assertThat(persisted.getPasswordHash()).isNotEqualTo(rawPassword);
        assertThat(persisted.getPasswordHash()).startsWith("{bcrypt}");
        assertThat(passwordEncoder.matches(rawPassword, persisted.getPasswordHash())).isTrue();
    }
}
