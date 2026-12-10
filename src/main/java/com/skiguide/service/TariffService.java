package com.skiguide.service;

import com.skiguide.entity.Tariff;
import com.skiguide.exception.ResourceNotFoundException;
import com.skiguide.repository.TariffRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import com.skiguide.util.SortUtils;

import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.Set;

@Service
public class TariffService {

    private final TariffRepository tariffRepository;

    public TariffService(TariffRepository tariffRepository) {
        this.tariffRepository = tariffRepository;
    }

    public List<Tariff> findAll() {
        return tariffRepository.findAll();
    }

    public Tariff findById(Long id) {

        return tariffRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Тариф не найден: " + id
                        )
                );
    }

    @Transactional
    public Tariff save(Long id, Tariff source) {

        Tariff tariff = id == null
                ? new Tariff()
                : findById(id);

        tariff.setName(source.getName());
        tariff.setPrice(source.getPrice());
        tariff.setDuration(source.getDuration());
        tariff.setDescription(source.getDescription());

        return tariffRepository.save(tariff);
    }

    @Transactional
    public void delete(Long id) {
        tariffRepository.delete(findById(id));
    }

    public List<Tariff> search(
            String keyword,
            BigDecimal maxPrice,
            String sortBy,
            String direction
    ) {

        Sort sort = SortUtils.createSort(
                sortBy,
                direction,
                Set.of("id", "name", "price", "duration"),
                "name"
        );

        return tariffRepository.search(
                keyword == null ? "" : keyword.trim(),
                maxPrice,
                sort
        );
    }
}