package com.skiguide.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute(
                "title",
                "SkiGuide"
        );

        model.addAttribute(
                "description",
                "Информационно-справочная система горнолыжного курорта"
        );

        return "index";
    }
}
