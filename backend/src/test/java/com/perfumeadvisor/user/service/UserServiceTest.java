package com.perfumeadvisor.user.service;

import com.perfumeadvisor.user.User;
import com.perfumeadvisor.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("createUser trims and lowercases email before saving")
    void createUserNormalizesEmail() {
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User created = userService.createUser("  Alice.Smith@Example.COM  ", "hashed-pw");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("alice.smith@example.com");
        assertThat(created.getEmail()).isEqualTo("alice.smith@example.com");
    }

    @Test
    @DisplayName("findByEmail trims and lowercases email before querying repository")
    void findByEmailNormalizesEmail() {
        User user = new User("bob@example.com", "hashed-pw");
        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(user));

        Optional<User> result = userService.findByEmail("  BOB@Example.com ");

        verify(userRepository).findByEmail("bob@example.com");
        assertThat(result).contains(user);
    }

    @Test
    @DisplayName("blank or null email throws IllegalArgumentException")
    void blankEmailThrowsException() {
        assertThatThrownBy(() -> userService.createUser("   ", "hashed-pw"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> userService.findByEmail(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
