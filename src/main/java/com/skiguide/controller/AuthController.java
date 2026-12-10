package com.skiguide.controller;

import com.skiguide.dto.RegistrationDto;
import com.skiguide.service.UserService;

import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registrationForm(Model model) {

        model.addAttribute(
                "user",
                new RegistrationDto()
        );

        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("user") RegistrationDto dto,
            BindingResult bindingResult,
            Model model
    ) {

        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {

            userService.register(dto);

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "register";

        } catch (DataIntegrityViolationException e) {

            model.addAttribute(
                    "error",
                    "Логин или электронная почта уже используются"
            );

            return "register";
        }

        return "redirect:/login?registered";
    }
}