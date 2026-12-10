package com.skiguide.controller;

import com.skiguide.entity.enums.Role;
import com.skiguide.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.NoSuchElementException;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public String users(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "username") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model
    ) {

        model.addAttribute(
                "users",
                userService.search(
                        keyword,
                        role,
                        sortBy,
                        direction
                )
        );

        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedRole", role);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        model.addAttribute("roles", Role.values());

        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(
            @PathVariable Long id,
            @RequestParam Role role,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {

        try {

            userService.changeRole(
                    id,
                    role,
                    principal.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Роль пользователя успешно изменена"
            );

        } catch (IllegalArgumentException |
                 NoSuchElementException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/users";
    }
}