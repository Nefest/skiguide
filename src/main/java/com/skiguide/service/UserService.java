package com.skiguide.service;

import com.skiguide.dto.RegistrationDto;
import com.skiguide.entity.User;
import com.skiguide.entity.enums.Role;
import com.skiguide.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import java.util.List;
import java.util.NoSuchElementException;

import com.skiguide.util.SortUtils;

import org.springframework.data.domain.Sort;

import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegistrationDto dto) {

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException(
                    "Пользователь с таким логином уже существует"
            );
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException(
                    "Такая электронная почта уже зарегистрирована"
            );
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException(
                    "Пароли не совпадают"
            );
        }

        if (dto.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Пароль превышает допустимую длину"
            );
        }

        User user = new User();

        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());

        user.setPassword(
                passwordEncoder.encode(dto.getPassword())
        );

        user.setRole(Role.VISITOR);

        return userRepository.save(user);
    }
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public void changeRole(
            Long userId,
            Role role,
            String currentUsername
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Пользователь не найден"
                        )
                );

        if (user.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException(
                    "Нельзя изменить собственную роль"
            );
        }

        user.setRole(role);

        userRepository.save(user);
    }

    public List<User> search(
            String keyword,
            Role role,
            String sortBy,
            String direction
    ) {

        Sort sort = SortUtils.createSort(
                sortBy,
                direction,
                Set.of("id", "username", "email", "role"),
                "username"
        );

        return userRepository.search(
                keyword == null ? "" : keyword.trim(),
                role,
                sort
        );
    }
}