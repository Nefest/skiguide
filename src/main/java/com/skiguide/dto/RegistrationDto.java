package com.skiguide.dto;

import jakarta.validation.constraints.*;

public class RegistrationDto {

    @NotBlank(message = "Введите логин")
    @Size(
            min = 3,
            max = 50,
            message = "Логин должен содержать от 3 до 50 символов"
    )
    private String username;

    @NotBlank(message = "Введите электронную почту")
    @Email(message = "Некорректный адрес электронной почты")
    private String email;

    @NotBlank(message = "Введите пароль")
    @Size(
            min = 8,
            max = 72,
            message = "Пароль должен содержать от 8 до 72 символов"
    )
    private String password;

    @NotBlank(message = "Подтвердите пароль")
    private String confirmPassword;

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public RegistrationDto() {
    }
}