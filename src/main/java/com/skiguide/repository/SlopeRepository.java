package com.skiguide.repository;

import com.skiguide.entity.Slope;
import com.skiguide.entity.enums.Difficulty;
import com.skiguide.entity.enums.ObjectStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SlopeRepository
        extends JpaRepository<Slope, Long> {

    List<Slope> findByNameContainingIgnoreCase(String name);

    List<Slope> findByDifficulty(Difficulty difficulty);

    List<Slope> findByStatus(ObjectStatus status);

    long countByStatus(ObjectStatus status);

    boolean existsByName(String name);
}