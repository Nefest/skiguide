package com.skiguide.repository;

import com.skiguide.entity.Lift;
import com.skiguide.entity.enums.LiftType;
import com.skiguide.entity.enums.ObjectStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LiftRepository
        extends JpaRepository<Lift, Long> {

    List<Lift> findByNameContainingIgnoreCase(String name);

    List<Lift> findByType(LiftType type);

    List<Lift> findByStatus(ObjectStatus status);

    long countByStatus(ObjectStatus status);

    boolean existsByName(String name);
}