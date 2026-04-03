package com.rs.payments.wallet.service.impl;

import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    @DisplayName("Should create user successfully")
    void shouldCreateUser() {
        // Given
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");

        UUID id = UUID.randomUUID();
        User savedUser = new User(id, "testuser", "test@example.com", null);
        when(userRepository.save(user)).thenReturn(savedUser);

        // When
        User result = userService.createUser(user);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("testuser", result.getUsername());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("Should throw DataIntegrityViolationException for duplicate username")
    void shouldThrowForDuplicateUsername() {
        User user = new User();
        user.setUsername("duplicate");
        user.setEmail("unique@example.com");

        when(userRepository.existsByUsername("duplicate")).thenReturn(true);

        assertThrows(DataIntegrityViolationException.class, () -> userService.createUser(user));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw DataIntegrityViolationException for duplicate email")
    void shouldThrowForDuplicateEmail() {
        User user = new User();
        user.setUsername("uniqueuser");
        user.setEmail("duplicate@example.com");

        when(userRepository.existsByUsername("uniqueuser")).thenReturn(false);
        when(userRepository.existsByEmail("duplicate@example.com")).thenReturn(true);

        assertThrows(DataIntegrityViolationException.class, () -> userService.createUser(user));
        verify(userRepository, never()).save(any());
    }
}
