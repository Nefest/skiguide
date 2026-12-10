package com.skiguide.config;

import com.skiguide.entity.User;
import com.skiguide.entity.enums.Role;
import com.skiguide.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserInitializer {

    @Bean
    public CommandLineRunner initializeUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${skiguide.admin.password:}") String adminPassword,
            @Value("${skiguide.employee.password:}") String employeePassword
    ) {

        return args -> {

            if (!adminPassword.isBlank()
                    && !userRepository.existsByUsername("admin")) {

                User admin = new User();

                admin.setUsername("admin");
                admin.setEmail("admin@skiguide.local");

                admin.setPassword(
                        passwordEncoder.encode(adminPassword)
                );

                admin.setRole(Role.ADMIN);

                userRepository.save(admin);
            }

            if (!employeePassword.isBlank()
                    && !userRepository.existsByUsername("employee")) {

                User employee = new User();

                employee.setUsername("employee");
                employee.setEmail("employee@skiguide.local");

                employee.setPassword(
                        passwordEncoder.encode(employeePassword)
                );

                employee.setRole(Role.EMPLOYEE);

                userRepository.save(employee);
            }
        };
    }
}