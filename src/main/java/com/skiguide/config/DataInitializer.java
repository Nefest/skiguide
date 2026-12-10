package com.skiguide.config;

import com.skiguide.entity.*;
import com.skiguide.entity.enums.*;
import com.skiguide.repository.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import org.springframework.context.annotation.Profile;

@Configuration
@Profile("demo")
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeData(
            SlopeRepository slopeRepository,
            LiftRepository liftRepository,
            TariffRepository tariffRepository,
            WeatherRepository weatherRepository
    ) {

        return args -> {

            if (liftRepository.count() == 0) {

                Lift lift1 = new Lift();

                lift1.setName("Северный");
                lift1.setType(LiftType.CHAIRLIFT);
                lift1.setCapacity(1800);
                lift1.setStatus(ObjectStatus.OPEN);
                lift1.setOpeningTime(LocalTime.of(9, 0));
                lift1.setClosingTime(LocalTime.of(17, 0));

                Lift lift2 = new Lift();

                lift2.setName("Вершина");
                lift2.setType(LiftType.GONDOLA);
                lift2.setCapacity(2400);
                lift2.setStatus(ObjectStatus.OPEN);
                lift2.setOpeningTime(LocalTime.of(9, 0));
                lift2.setClosingTime(LocalTime.of(17, 0));

                liftRepository.saveAll(List.of(lift1, lift2));
            }

            if (slopeRepository.count() == 0) {

                Slope slope1 = createSlope(
                        "Снежная",
                        Difficulty.GREEN,
                        800,
                        100,
                        ObjectStatus.OPEN,
                        "Учебная трасса для начинающих"
                );

                Slope slope2 = createSlope(
                        "Панорама",
                        Difficulty.BLUE,
                        1500,
                        250,
                        ObjectStatus.OPEN,
                        "Живописная трасса средней сложности"
                );

                Slope slope3 = createSlope(
                        "Вираж",
                        Difficulty.RED,
                        2100,
                        450,
                        ObjectStatus.OPEN,
                        "Трасса для опытных лыжников"
                );

                Slope slope4 = createSlope(
                        "Вершина",
                        Difficulty.BLACK,
                        2800,
                        650,
                        ObjectStatus.CLOSED,
                        "Трасса экспертного уровня"
                );

                List<Lift> lifts = liftRepository.findAll();

                lifts.stream()
                        .filter(l -> l.getName().equals("Северный"))
                        .findFirst()
                        .ifPresent(l -> {
                            slope1.getLifts().add(l);
                            slope2.getLifts().add(l);
                        });

                lifts.stream()
                        .filter(l -> l.getName().equals("Вершина"))
                        .findFirst()
                        .ifPresent(l -> {
                            slope2.getLifts().add(l);
                            slope3.getLifts().add(l);
                            slope4.getLifts().add(l);
                        });

                slopeRepository.saveAll(
                        List.of(slope1, slope2, slope3, slope4)
                );
            }

            // Создание тарифов

            if (tariffRepository.count() == 0) {

                Tariff tariff1 = new Tariff();

                tariff1.setName("Ски-пасс на день");
                tariff1.setPrice(new BigDecimal("2500.00"));
                tariff1.setDuration(8);
                tariff1.setDescription("Доступ к открытым подъёмникам");

                Tariff tariff2 = new Tariff();

                tariff2.setName("Ски-пасс на 4 часа");
                tariff2.setPrice(new BigDecimal("1700.00"));
                tariff2.setDuration(4);
                tariff2.setDescription("Четыре часа катания");

                tariffRepository.saveAll(List.of(tariff1, tariff2));
            }

            // Создание погодных данных

            if (weatherRepository.count() == 0) {

                Weather weather = new Weather();

                weather.setTemperature(-8.0);
                weather.setWindSpeed(3.5);
                weather.setSnowDepth(75);

                weatherRepository.save(weather);
            }

            System.out.println("SkiGuide: данные проверены.");
        };
    }

    private Slope createSlope(
            String name,
            Difficulty difficulty,
            int length,
            int elevationDrop,
            ObjectStatus status,
            String description
    ) {

        Slope slope = new Slope();

        slope.setName(name);
        slope.setDifficulty(difficulty);
        slope.setLength(length);
        slope.setElevationDrop(elevationDrop);
        slope.setStatus(status);
        slope.setDescription(description);

        return slope;
    }
}