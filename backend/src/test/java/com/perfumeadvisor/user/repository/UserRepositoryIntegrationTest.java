package com.perfumeadvisor.user.repository;

import com.perfumeadvisor.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for {@link UserRepository} against a real PostgreSQL 17 container,
 * verifying Flyway V2 schema, Hibernate validation, and case-insensitive email uniqueness.
 */
@SpringBootTest
@Testcontainers
class UserRepositoryIntegrationTest {

    static {
        System.setProperty("user.timezone", "UTC");
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("UTC"));
    }

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("save persists a user with generated UUID and timestamps")
    void savePersistsUser() {
        User saved = userRepository.saveAndFlush(new User("alice@example.com", "hashed-pw"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo("alice@example.com");
        assertThat(saved.getPasswordHash()).isEqualTo("hashed-pw");
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("findByEmail returns matching user when present and empty when absent")
    void findByEmailReturnsUser() {
        userRepository.saveAndFlush(new User("bob@example.com", "hashed-pw"));

        Optional<User> found = userRepository.findByEmail("bob@example.com");
        Optional<User> missing = userRepository.findByEmail("nobody@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("bob@example.com");
        assertThat(missing).isEmpty();
    }

    @Test
    @DisplayName("duplicate exact email is rejected by database unique constraint")
    void duplicateEmailIsRejected() {
        userRepository.saveAndFlush(new User("carol@example.com", "hash-1"));

        assertThatThrownBy(() ->
                userRepository.saveAndFlush(new User("carol@example.com", "hash-2"))
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("case-insensitive duplicate email is rejected by lower(email) unique index")
    void caseInsensitiveDuplicateEmailIsRejected() {
        userRepository.saveAndFlush(new User("dave@example.com", "hash-1"));

        assertThatThrownBy(() ->
                userRepository.saveAndFlush(new User("Dave@Example.COM", "hash-2"))
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
}
