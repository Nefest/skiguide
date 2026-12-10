package com.skiguide.controller;

import com.skiguide.entity.Tariff;
import com.skiguide.service.TariffService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class TariffController {

    private final TariffService tariffService;

    public TariffController(TariffService tariffService) {
        this.tariffService = tariffService;
    }

    @InitBinder("tariff")
    public void initBinder(WebDataBinder binder) {

        binder.setAllowedFields(
                "name", "price", "duration", "description"
        );
    }

    @GetMapping("/tariffs")
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model
    ) {

        model.addAttribute(
                "tariffs",
                tariffService.search(
                        keyword,
                        maxPrice,
                        sortBy,
                        direction
                )
        );

        model.addAttribute("keyword", keyword);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        return "tariffs/list";
    }

    @GetMapping("/manage/tariffs/new")
    public String createForm(Model model) {

        prepareForm(model, new Tariff(), null);

        return "tariffs/form";
    }

    @GetMapping("/manage/tariffs/{id}/edit")
    public String editForm(
            @PathVariable Long id,
            Model model
    ) {

        prepareForm(model, tariffService.findById(id), id);

        return "tariffs/form";
    }

    @PostMapping({
            "/manage/tariffs/new",
            "/manage/tariffs/{id}/edit"
    })
    public String save(
            @PathVariable(required = false) Long id,
            @Valid @ModelAttribute("tariff") Tariff tariff,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (result.hasErrors()) {
            prepareForm(model, tariff, id);
            return "tariffs/form";
        }

        tariffService.save(id, tariff);

        redirectAttributes.addFlashAttribute(
                "success",
                "Тариф успешно сохранён"
        );

        return "redirect:/tariffs";
    }

    @PostMapping("/manage/tariffs/{id}/delete")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {

        tariffService.delete(id);

        redirectAttributes.addFlashAttribute(
                "success",
                "Тариф успешно удалён"
        );

        return "redirect:/tariffs";
    }

    private void prepareForm(
            Model model,
            Tariff tariff,
            Long id
    ) {

        model.addAttribute("tariff", tariff);
        model.addAttribute("recordId", id);
        model.addAttribute("editMode", id != null);
    }
}