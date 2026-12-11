package com.skiguide.repository;

import com.skiguide.entity.Weather;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WeatherRepository
        extends JpaRepository<Weather, Long> {

    Optional<Weather> findFirstByOrderByUpdatedAtDesc();

    List<Weather> findTop30ByOrderByUpdatedAtDesc();

    @Query("""
    SELECT w FROM Weather w
    WHERE (:minTemp IS NULL OR w.temperature >= :minTemp)
    AND (:maxTemp IS NULL OR w.temperature <= :maxTemp)
    """)
    List<Weather> search(
            @Param("minTemp") Double minTemp,
            @Param("maxTemp") Double maxTemp,
            Sort sort
    );
}