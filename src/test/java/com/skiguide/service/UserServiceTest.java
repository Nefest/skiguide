package com.skiguide.service;

import com.skiguide.dto.RegistrationDto;
import com.skiguide.entity.User;
import com.skiguide.entity.enums.Role;
import com.skiguide.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private RegistrationDto createDto() {

        RegistrationDto dto = new RegistrationDto();

        dto.setUsername("testuser");
        dto.setEmail("test@example.com");
        dto.setPassword("Password123");
        dto.setConfirmPassword("Password123");

        return dto;
    }

    @Test
    void shouldRegisterVisitor() {

        RegistrationDto dto = createDto();

        when(passwordEncoder.encode("Password123"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        User user = userService.register(dto);

        assertEquals(Role.VISITOR, user.getRole());

        assertEquals(
                "encoded-password",
                user.getPassword()
        );
    }

    @Test
    void shouldRejectDuplicateUsername() {

        RegistrationDto dto = createDto();

        when(userRepository.existsByUsername("testuser"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(dto)
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    void shouldRejectDifferentPasswords() {

        RegistrationDto dto = createDto();

        dto.setConfirmPassword("AnotherPassword");

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(dto)
        );
    }

    @Test
    void shouldRejectReservedUsername() {

        RegistrationDto dto = createDto();

        dto.setUsername("admin");

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(dto)
        );
    }
}