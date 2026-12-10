package com.skiguide.repository;

import com.skiguide.entity.Lift;
import com.skiguide.entity.enums.LiftType;
import com.skiguide.entity.enums.ObjectStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LiftRepository
        extends JpaRepository<Lift, Long> {

    List<Lift> findByNameContainingIgnoreCase(String name);

    List<Lift> findByType(LiftType type);

    List<Lift> findByStatus(ObjectStatus status);

    long countByStatus(ObjectStatus status);

    boolean existsByName(String name);

    @Query("""
    SELECT l FROM Lift l
    WHERE LOWER(l.name)
        LIKE LOWER(CONCAT('%', :keyword, '%'))
    AND (:type IS NULL OR l.type = :type)
    AND (:status IS NULL OR l.status = :status)
    """)
    List<Lift> search(
            @Param("keyword") String keyword,
            @Param("type") LiftType type,
            @Param("status") ObjectStatus status,
            Sort sort
    );

}