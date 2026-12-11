package com.skiguide.controller;

import com.skiguide.service.FavoriteService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(
            FavoriteService favoriteService
    ) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public String list(
            Principal principal,
            Model model
    ) {

        model.addAttribute(
                "slopes",
                favoriteService.findAll(principal.getName())
        );

        return "favorites/list";
    }

    @PostMapping("/{id}/add")
    public String add(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {

        favoriteService.add(principal.getName(), id);

        redirectAttributes.addFlashAttribute(
                "success",
                "Трасса добавлена в избранное"
        );

        return "redirect:/slopes";
    }

    @PostMapping("/{id}/remove")
    public String remove(
            @PathVariable Long id,
            Principal principal
    ) {

        favoriteService.remove(principal.getName(), id);

        return "redirect:/favorites";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(
            @PathVariable Long id,
            Principal principal
    ) {

        String username = principal.getName();

        if (favoriteService.findFavoriteIds(username)
                .contains(id)) {

            favoriteService.remove(username, id);

        } else {

            favoriteService.add(username, id);
        }

        return "redirect:/slopes";
    }
}