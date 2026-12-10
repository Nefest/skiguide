package com.skiguide.service;

import com.skiguide.entity.Weather;
import com.skiguide.exception.ResourceNotFoundException;
import com.skiguide.repository.WeatherRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import com.skiguide.util.SortUtils;
import java.util.Set;

@Service
public class WeatherService {

    private final WeatherRepository weatherRepository;

    public WeatherService(WeatherRepository weatherRepository) {
        this.weatherRepository = weatherRepository;
    }

    public List<Weather> findAll() {

        return weatherRepository.findAll(
                Sort.by(Sort.Direction.DESC, "updatedAt")
        );
    }

    public Weather findById(Long id) {

        return weatherRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Запись о погоде не найдена: " + id
                        )
                );
    }

    @Transactional
    public Weather save(Long id, Weather source) {

        Weather weather = id == null
                ? new Weather()
                : findById(id);

        weather.setTemperature(source.getTemperature());
        weather.setWindSpeed(source.getWindSpeed());
        weather.setSnowDepth(source.getSnowDepth());

        if (id == null) {
            weather.setUpdatedAt(LocalDateTime.now());
        }

        return weatherRepository.save(weather);
    }

    @Transactional
    public void delete(Long id) {
        weatherRepository.delete(findById(id));
    }

    public List<Weather> search(
            Double minTemp,
            Double maxTemp,
            String sortBy,
            String direction
    ) {

        if (minTemp != null
                && maxTemp != null
                && minTemp > maxTemp) {

            throw new IllegalArgumentException(
                    "Минимальная температура не может "
                            + "превышать максимальную"
            );
        }

        Sort sort = SortUtils.createSort(
                sortBy,
                direction,
                Set.of(
                        "id",
                        "updatedAt",
                        "temperature",
                        "windSpeed",
                        "snowDepth"
                ),
                "updatedAt"
        );

        return weatherRepository.search(
                minTemp,
                maxTemp,
                sort
        );
    }
}