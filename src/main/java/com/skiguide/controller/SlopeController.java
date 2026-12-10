package com.skiguide.controller;

import com.skiguide.repository.SlopeRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SlopeController {

    private final SlopeRepository slopeRepository;

    public SlopeController(SlopeRepository slopeRepository) {
        this.slopeRepository = slopeRepository;
    }

    @GetMapping("/slopes")
    public String getSlopes(Model model) {

        model.addAttribute(
                "slopes",
                slopeRepository.findAll()
        );

        return "slopes/list";
    }
}