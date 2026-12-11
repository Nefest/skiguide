package com.skiguide.controller;

import com.skiguide.entity.Slope;
import com.skiguide.entity.enums.Difficulty;
import com.skiguide.entity.enums.ObjectStatus;
import com.skiguide.service.SlopeService;

import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.skiguide.service.LiftService;
import com.skiguide.service.FavoriteService;
import com.skiguide.entity.Lift;
import java.util.List;
import java.security.Principal;

@Controller
public class SlopeController {

    private final SlopeService slopeService;
    private final LiftService liftService;
    private final FavoriteService favoriteService;

    public SlopeController(
            SlopeService slopeService,
            LiftService liftService,
            FavoriteService favoriteService
    ) {
        this.slopeService = slopeService;
        this.liftService = liftService;
        this.favoriteService = favoriteService;
    }

    @InitBinder("slope")
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields(
                "name",
                "difficulty",
                "length",
                "elevationDrop",
                "status",
                "description"
        );
    }


    @GetMapping("/slopes")
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) ObjectStatus status,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Principal principal,
            Model model
    ) {

        model.addAttribute(
                "slopes",
                slopeService.search(
                        keyword,
                        difficulty,
                        status,
                        sortBy,
                        direction
                )
        );

        model.addAttribute("keyword", keyword);
        model.addAttribute("difficulty", difficulty);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        model.addAttribute(
                "difficulties",
                Difficulty.values()
        );

        model.addAttribute(
                "statuses",
                ObjectStatus.values()
        );

        model.addAttribute(
                "favoriteIds",
                favoriteService.findFavoriteIds(
                        principal.getName()
                )
        );

        return "slopes/list";
    }


    @GetMapping("/manage/slopes/new")
    public String createForm(Model model) {

        prepareForm(model, new Slope(), false, null);

        return "slopes/form";
    }

    @PostMapping("/manage/slopes/new")
    public String create(
            @Valid @ModelAttribute("slope") Slope slope,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (result.hasErrors()) {
            prepareForm(model, slope, false, null);
            return "slopes/form";
        }

        try {
            slopeService.create(slope);

        } catch (IllegalArgumentException |
                 DataIntegrityViolationException e) {

            model.addAttribute(
                    "error",
                    "Не удалось создать трассу. Проверьте название."
            );

            prepareForm(model, slope, false, null);

            return "slopes/form";
        }

        redirectAttributes.addFlashAttribute(
                "success",
                "Трасса успешно добавлена"
        );

        return "redirect:/slopes";
    }

    @GetMapping("/manage/slopes/{id}/edit")
    public String editForm(
            @PathVariable Long id,
            Model model
    ) {

        prepareForm(
                model,
                slopeService.findById(id),
                true,
                id
        );

        return "slopes/form";
    }

    @PostMapping("/manage/slopes/{id}/edit")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("slope") Slope slope,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (result.hasErrors()) {
            prepareForm(model, slope, true, id);
            return "slopes/form";
        }

        try {
            slopeService.update(id, slope);

        } catch (IllegalArgumentException |
                 DataIntegrityViolationException e) {

            model.addAttribute(
                    "error",
                    "Не удалось обновить трассу. Проверьте название."
            );

            prepareForm(model, slope, true, id);

            return "slopes/form";
        }

        redirectAttributes.addFlashAttribute(
                "success",
                "Трасса успешно обновлена"
        );

        return "redirect:/slopes";
    }

    @PostMapping("/manage/slopes/{id}/delete")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {

        try {
            slopeService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Трасса успешно удалена"
            );

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Не удалось удалить трассу"
            );
        }

        return "redirect:/slopes";
    }

    @GetMapping("/manage/slopes/{id}/lifts")
    public String connections(
            @PathVariable Long id,
            Model model
    ) {

        Slope slope = slopeService.findWithLifts(id);

        model.addAttribute("slope", slope);
        model.addAttribute("lifts", liftService.findAll());

        model.addAttribute(
                "selectedIds",
                slope.getLifts()
                        .stream()
                        .map(Lift::getId)
                        .toList()
        );

        return "slopes/connections";
    }

    @PostMapping("/manage/slopes/{id}/lifts")
    public String updateConnections(
            @PathVariable Long id,
            @RequestParam(required = false) List<Long> liftIds,
            RedirectAttributes redirectAttributes
    ) {

        try {

            slopeService.updateLifts(
                    id,
                    liftIds == null ? List.of() : liftIds
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Связи с подъёмниками обновлены"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/slopes";
    }

    @GetMapping("/slopes/{id}")
    public String details(
            @PathVariable Long id,
            Model model
    ) {

        model.addAttribute(
                "slope",
                slopeService.findWithLifts(id)
        );

        return "slopes/details";
    }

    private void prepareForm(
            Model model,
            Slope slope,
            boolean editMode,
            Long id
    ) {

        model.addAttribute("slope", slope);
        model.addAttribute("editMode", editMode);
        model.addAttribute("recordId", id);

        model.addAttribute(
                "difficulties",
                Difficulty.values()
        );

        model.addAttribute(
                "statuses",
                ObjectStatus.values()
        );
    }
}