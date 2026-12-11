package com.skiguide.repository;

import com.skiguide.entity.Slope;
import com.skiguide.entity.enums.Difficulty;
import com.skiguide.entity.enums.ObjectStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SlopeRepository
        extends JpaRepository<Slope, Long> {

    List<Slope> findByNameContainingIgnoreCase(String name);

    List<Slope> findByDifficulty(Difficulty difficulty);

    List<Slope> findByStatus(ObjectStatus status);

    long countByStatus(ObjectStatus status);

    boolean existsByName(String name);


    @Query("""
    SELECT s FROM Slope s
    WHERE (
        LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(COALESCE(s.description, ''))
            LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
    AND (:difficulty IS NULL OR s.difficulty = :difficulty)
    AND (:status IS NULL OR s.status = :status)
    """)
    List<Slope> search(
            @Param("keyword") String keyword,
            @Param("difficulty") Difficulty difficulty,
            @Param("status") ObjectStatus status,
            Sort sort
    );

    @Query("""
    SELECT DISTINCT s FROM Slope s
    LEFT JOIN FETCH s.lifts
    WHERE s.id = :id
    """)
    Optional<Slope> findWithLiftsById(
            @Param("id") Long id
    );

    long countByDifficulty(Difficulty difficulty);

    @Query("""
    SELECT COALESCE(SUM(s.length), 0)
    FROM Slope s
    """)
    Long sumTotalLength();

    @Query("""
    SELECT COALESCE(AVG(s.length), 0)
    FROM Slope s
    """)
    Double averageLength();
}