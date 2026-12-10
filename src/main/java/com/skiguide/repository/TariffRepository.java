package com.skiguide.repository;

import com.skiguide.entity.Tariff;

import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface TariffRepository
        extends JpaRepository<Tariff, Long> {

    List<Tariff> findByNameContainingIgnoreCase(String name);

    List<Tariff> findByPriceLessThanEqual(BigDecimal price);
}