package com.skiguide.controller;

import com.skiguide.entity.Lift;
import com.skiguide.entity.enums.LiftType;
import com.skiguide.entity.enums.ObjectStatus;
import com.skiguide.service.LiftService;

import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LiftController {

    private final LiftService liftService;

    public LiftController(LiftService liftService) {
        this.liftService = liftService;
    }

    @InitBinder("lift")
    public void initBinder(WebDataBinder binder) {

        binder.setAllowedFields(
                "name", "type", "capacity",
                "status", "openingTime", "closingTime"
        );
    }

    @GetMapping("/lifts")
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) LiftType type,
            @RequestParam(required = false) ObjectStatus status,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model
    ) {

        model.addAttribute(
                "lifts",
                liftService.search(
                        keyword,
                        type,
                        status,
                        sortBy,
                        direction
                )
        );

        model.addAttribute("keyword", keyword);
        model.addAttribute("type", type);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        model.addAttribute("types", LiftType.values());
        model.addAttribute("statuses", ObjectStatus.values());

        return "lifts/list";
    }

    @GetMapping("/manage/lifts/new")
    public String createForm(Model model) {

        prepareForm(model, new Lift(), null);

        return "lifts/form";
    }

    @GetMapping("/manage/lifts/{id}/edit")
    public String editForm(
            @PathVariable Long id,
            Model model
    ) {

        prepareForm(model, liftService.findById(id), id);

        return "lifts/form";
    }

    @PostMapping({
            "/manage/lifts/new",
            "/manage/lifts/{id}/edit"
    })
    public String save(
            @PathVariable(required = false) Long id,
            @Valid @ModelAttribute("lift") Lift lift,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (result.hasErrors()) {
            prepareForm(model, lift, id);
            return "lifts/form";
        }

        try {

            if (id == null) {
                liftService.create(lift);
            } else {
                liftService.update(id, lift);
            }

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            prepareForm(model, lift, id);

            return "lifts/form";

        } catch (DataIntegrityViolationException e) {

            model.addAttribute(
                    "error",
                    "Не удалось сохранить подъёмник"
            );

            prepareForm(model, lift, id);

            return "lifts/form";
        }

        redirectAttributes.addFlashAttribute(
                "success",
                "Подъёмник успешно сохранён"
        );

        return "redirect:/lifts";
    }

    @PostMapping("/manage/lifts/{id}/delete")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {

        liftService.delete(id);

        redirectAttributes.addFlashAttribute(
                "success",
                "Подъёмник успешно удалён"
        );

        return "redirect:/lifts";
    }

    private void prepareForm(
            Model model,
            Lift lift,
            Long id
    ) {

        model.addAttribute("lift", lift);
        model.addAttribute("recordId", id);
        model.addAttribute("editMode", id != null);
        model.addAttribute("types", LiftType.values());
        model.addAttribute("statuses", ObjectStatus.values());
    }
}