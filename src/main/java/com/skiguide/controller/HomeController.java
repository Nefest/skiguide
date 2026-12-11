package com.skiguide.controller;

import com.skiguide.repository.SlopeRepository;
import com.skiguide.repository.LiftRepository;
import com.skiguide.repository.TariffRepository;
import com.skiguide.repository.WeatherRepository;
import com.skiguide.entity.enums.ObjectStatus;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final SlopeRepository slopeRepository;
    private final LiftRepository liftRepository;
    private final TariffRepository tariffRepository;
    private final WeatherRepository weatherRepository;

    public HomeController(
            SlopeRepository slopeRepository,
            LiftRepository liftRepository,
            TariffRepository tariffRepository,
            WeatherRepository weatherRepository
    ) {
        this.slopeRepository = slopeRepository;
        this.liftRepository = liftRepository;
        this.tariffRepository = tariffRepository;
        this.weatherRepository = weatherRepository;
    }

    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute(
                "totalSlopes",
                slopeRepository.count()
        );

        model.addAttribute(
                "openSlopes",
                slopeRepository.countByStatus(ObjectStatus.OPEN)
        );

        model.addAttribute(
                "openLifts",
                liftRepository.countByStatus(ObjectStatus.OPEN)
        );

        model.addAttribute(
                "totalTariffs",
                tariffRepository.count()
        );

        var latestWeather = weatherRepository.findAll(
                PageRequest.of(
                        0,
                        1,
                        Sort.by(Sort.Direction.DESC, "updatedAt")
                )
        ).getContent();

        model.addAttribute(
                "weather",
                latestWeather.isEmpty()
                        ? null
                        : latestWeather.get(0)
        );

        return "index";
    }
}