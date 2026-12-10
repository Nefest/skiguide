package com.skiguide.controller;

import com.skiguide.entity.Weather;
import com.skiguide.service.WeatherService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @InitBinder("weather")
    public void initBinder(WebDataBinder binder) {

        binder.setAllowedFields(
                "temperature", "windSpeed", "snowDepth"
        );
    }

    @GetMapping("/weather")
    public String list(
            @RequestParam(required = false) Double minTemp,
            @RequestParam(required = false) Double maxTemp,
            @RequestParam(defaultValue = "updatedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            Model model
    ) {

        try {

            model.addAttribute(
                    "observations",
                    weatherService.search(
                            minTemp,
                            maxTemp,
                            sortBy,
                            direction
                    )
            );

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("observations", List.of());
        }

        model.addAttribute("minTemp", minTemp);
        model.addAttribute("maxTemp", maxTemp);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        return "weather/list";
    }

    @GetMapping("/manage/weather/new")
    public String createForm(Model model) {

        prepareForm(model, new Weather(), null);

        return "weather/form";
    }

    @GetMapping("/manage/weather/{id}/edit")
    public String editForm(
            @PathVariable Long id,
            Model model
    ) {

        prepareForm(model, weatherService.findById(id), id);

        return "weather/form";
    }

    @PostMapping({
            "/manage/weather/new",
            "/manage/weather/{id}/edit"
    })
    public String save(
            @PathVariable(required = false) Long id,
            @Valid @ModelAttribute("weather") Weather weather,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (result.hasErrors()) {
            prepareForm(model, weather, id);
            return "weather/form";
        }

        weatherService.save(id, weather);

        redirectAttributes.addFlashAttribute(
                "success",
                "Погодные данные успешно сохранены"
        );

        return "redirect:/weather";
    }

    @PostMapping("/manage/weather/{id}/delete")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {

        weatherService.delete(id);

        redirectAttributes.addFlashAttribute(
                "success",
                "Запись успешно удалена"
        );

        return "redirect:/weather";
    }

    private void prepareForm(
            Model model,
            Weather weather,
            Long id
    ) {

        model.addAttribute("weather", weather);
        model.addAttribute("recordId", id);
        model.addAttribute("editMode", id != null);
    }
}