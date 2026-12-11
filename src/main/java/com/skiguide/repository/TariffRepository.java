package com.skiguide.repository;

import com.skiguide.entity.Tariff;

import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TariffRepository
        extends JpaRepository<Tariff, Long> {

    List<Tariff> findByNameContainingIgnoreCase(String name);

    List<Tariff> findByPriceLessThanEqual(BigDecimal price);

    @Query("""
    SELECT t FROM Tariff t
    WHERE (
        LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(COALESCE(t.description, ''))
            LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
    AND (:maxPrice IS NULL OR t.price <= :maxPrice)
    """)
    List<Tariff> search(
            @Param("keyword") String keyword,
            @Param("maxPrice") BigDecimal maxPrice,
            Sort sort
    );

    @Query("""
    SELECT COALESCE(AVG(t.price), 0)
    FROM Tariff t
    """)
    Double averagePrice();

    @Query("""
    SELECT COALESCE(MIN(t.price), 0)
    FROM Tariff t
    """)
    BigDecimal minPrice();

    @Query("""
    SELECT COALESCE(MAX(t.price), 0)
    FROM Tariff t
    """)
    BigDecimal maxPrice();
}