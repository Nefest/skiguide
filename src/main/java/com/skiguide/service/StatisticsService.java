package com.skiguide.service;

import com.skiguide.dto.StatisticsDto;
import com.skiguide.dto.PopularSlopeDto;

import com.skiguide.entity.Weather;
import com.skiguide.entity.enums.Difficulty;
import com.skiguide.entity.enums.ObjectStatus;

import com.skiguide.repository.SlopeRepository;
import com.skiguide.repository.LiftRepository;
import com.skiguide.repository.TariffRepository;
import com.skiguide.repository.WeatherRepository;
import com.skiguide.repository.UserRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Service
public class StatisticsService {

    private final SlopeRepository slopeRepository;
    private final LiftRepository liftRepository;
    private final TariffRepository tariffRepository;
    private final WeatherRepository weatherRepository;
    private final UserRepository userRepository;

    public StatisticsService(
            SlopeRepository slopeRepository,
            LiftRepository liftRepository,
            TariffRepository tariffRepository,
            WeatherRepository weatherRepository,
            UserRepository userRepository
    ) {
        this.slopeRepository = slopeRepository;
        this.liftRepository = liftRepository;
        this.tariffRepository = tariffRepository;
        this.weatherRepository = weatherRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public StatisticsDto getStatistics() {

        // 1. Статистика трасс

        long totalSlopes = slopeRepository.count();

        long openSlopes =
                slopeRepository.countByStatus(
                        ObjectStatus.OPEN
                );

        long closedSlopes =
                slopeRepository.countByStatus(
                        ObjectStatus.CLOSED
                );

        long maintenanceSlopes =
                slopeRepository.countByStatus(
                        ObjectStatus.MAINTENANCE
                );

        double openSlopePercent = totalSlopes == 0
                ? 0
                : 100.0 * openSlopes / totalSlopes;

        // 2. Статистика подъёмников

        long totalLifts = liftRepository.count();

        long openLifts =
                liftRepository.countByStatus(
                        ObjectStatus.OPEN
                );

        long closedLifts =
                liftRepository.countByStatus(
                        ObjectStatus.CLOSED
                );

        long maintenanceLifts =
                liftRepository.countByStatus(
                        ObjectStatus.MAINTENANCE
                );

        // 3. Распределение сложности

        List<String> difficultyLabels =
                Arrays.stream(Difficulty.values())
                        .map(Difficulty::getLabel)
                        .toList();

        List<Long> difficultyCounts =
                Arrays.stream(Difficulty.values())
                        .map(slopeRepository::countByDifficulty)
                        .toList();

        // 4. Статусы подъёмников

        List<String> liftStatusLabels = List.of(
                "Открыты",
                "Закрыты",
                "Обслуживание"
        );

        List<Long> liftStatusCounts = List.of(
                openLifts,
                closedLifts,
                maintenanceLifts
        );

        // 5. Погодные наблюдения

        List<Weather> observations =
                weatherRepository
                        .findTop30ByOrderByUpdatedAtDesc()
                        .stream()
                        .sorted(
                                Comparator.comparing(
                                        Weather::getUpdatedAt
                                )
                        )
                        .toList();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "dd.MM HH:mm"
                );

        List<String> weatherLabels =
                observations.stream()
                        .map(w -> w.getUpdatedAt()
                                .format(formatter))
                        .toList();

        List<Double> temperatures =
                observations.stream()
                        .map(Weather::getTemperature)
                        .toList();

        List<Integer> snowDepths =
                observations.stream()
                        .map(Weather::getSnowDepth)
                        .toList();

        // 6. Популярность трасс

        List<PopularSlopeDto> popularSlopes =
                userRepository.findPopularSlopes(
                        PageRequest.of(0, 5)
                );

        List<String> popularSlopeLabels =
                popularSlopes.stream()
                        .map(PopularSlopeDto::name)
                        .toList();

        List<Long> popularSlopeCounts =
                popularSlopes.stream()
                        .map(PopularSlopeDto::favoriteCount)
                        .toList();

        // 7. Формирование результата

        return new StatisticsDto(

                totalSlopes,
                openSlopes,
                closedSlopes,
                maintenanceSlopes,

                totalLifts,
                openLifts,
                closedLifts,
                maintenanceLifts,

                slopeRepository.sumTotalLength(),
                slopeRepository.averageLength(),
                openSlopePercent,

                tariffRepository.count(),
                tariffRepository.averagePrice(),
                tariffRepository.minPrice(),
                tariffRepository.maxPrice(),

                difficultyLabels,
                difficultyCounts,

                liftStatusLabels,
                liftStatusCounts,

                weatherLabels,
                temperatures,
                snowDepths,

                popularSlopeLabels,
                popularSlopeCounts
        );
    }
}