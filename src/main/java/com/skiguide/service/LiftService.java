package com.skiguide.service;

import com.skiguide.entity.Lift;
import com.skiguide.exception.ResourceNotFoundException;
import com.skiguide.repository.LiftRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import com.skiguide.entity.enums.LiftType;
import com.skiguide.entity.enums.ObjectStatus;
import com.skiguide.util.SortUtils;

import org.springframework.data.domain.Sort;

import java.util.Set;

@Service
public class LiftService {

    private final LiftRepository liftRepository;
    private final EntityManager entityManager;

    public LiftService(
            LiftRepository liftRepository,
            EntityManager entityManager
    ) {
        this.liftRepository = liftRepository;
        this.entityManager = entityManager;
    }

    public List<Lift> findAll() {
        return liftRepository.findAll();
    }

    public Lift findById(Long id) {
        return liftRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Подъёмник не найден: " + id
                        )
                );
    }

    @Transactional
    public Lift create(Lift source) {

        validate(source);

        if (liftRepository.existsByName(source.getName())) {
            throw new IllegalArgumentException(
                    "Подъёмник с таким названием уже существует"
            );
        }

        Lift lift = new Lift();

        copyFields(source, lift);

        return liftRepository.save(lift);
    }

    @Transactional
    public Lift update(Long id, Lift source) {

        validate(source);

        Lift lift = findById(id);

        if (!lift.getName().equals(source.getName())
                && liftRepository.existsByName(source.getName())) {

            throw new IllegalArgumentException(
                    "Подъёмник с таким названием уже существует"
            );
        }

        copyFields(source, lift);

        return liftRepository.save(lift);
    }

    @Transactional
    public void delete(Long id) {

        Lift lift = findById(id);

        entityManager.createNativeQuery(
                        "DELETE FROM slope_lifts WHERE lift_id = :id"
                )
                .setParameter("id", id)
                .executeUpdate();

        liftRepository.delete(lift);
    }

    private void validate(Lift lift) {

        if (lift.getOpeningTime() == null
                || lift.getClosingTime() == null
                || !lift.getClosingTime()
                .isAfter(lift.getOpeningTime())) {

            throw new IllegalArgumentException(
                    "Время закрытия должно быть позже времени открытия"
            );
        }
    }

    private void copyFields(Lift source, Lift target) {

        target.setName(source.getName());
        target.setType(source.getType());
        target.setCapacity(source.getCapacity());
        target.setStatus(source.getStatus());
        target.setOpeningTime(source.getOpeningTime());
        target.setClosingTime(source.getClosingTime());
    }


    public List<Lift> search(
            String keyword,
            LiftType type,
            ObjectStatus status,
            String sortBy,
            String direction
    ) {

        Sort sort = SortUtils.createSort(
                sortBy,
                direction,
                Set.of(
                        "id",
                        "name",
                        "type",
                        "capacity",
                        "status",
                        "openingTime",
                        "closingTime"
                ),
                "name"
        );

        return liftRepository.search(
                keyword == null ? "" : keyword.trim(),
                type,
                status,
                sort
        );
    }
}