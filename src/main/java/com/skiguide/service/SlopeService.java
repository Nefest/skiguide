package com.skiguide.service;

import com.skiguide.entity.Slope;
import com.skiguide.exception.ResourceNotFoundException;
import com.skiguide.repository.SlopeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import java.util.List;

@Service
public class SlopeService {

    private final SlopeRepository slopeRepository;
    private final EntityManager entityManager;

    public SlopeService(
            SlopeRepository slopeRepository,
            EntityManager entityManager
    ) {
        this.slopeRepository = slopeRepository;
        this.entityManager = entityManager;
    }

    public List<Slope> findAll() {
        return slopeRepository.findAll();
    }

    public Slope findById(Long id) {
        return slopeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Трасса не найдена: " + id
                        )
                );
    }

    @Transactional
    public Slope create(Slope slope) {

        if (slopeRepository.existsByName(slope.getName())) {
            throw new IllegalArgumentException(
                    "Трасса с таким названием уже существует"
            );
        }

        Slope newSlope = new Slope();

        copyFields(slope, newSlope);

        return slopeRepository.save(newSlope);
    }

    @Transactional
    public Slope update(Long id, Slope updatedSlope) {

        Slope slope = findById(id);

        if (!slope.getName().equals(updatedSlope.getName())
                && slopeRepository.existsByName(
                updatedSlope.getName())) {

            throw new IllegalArgumentException(
                    "Трасса с таким названием уже существует"
            );
        }

        copyFields(updatedSlope, slope);

        return slopeRepository.save(slope);
    }

    @Transactional
    public void delete(Long id) {

        Slope slope = findById(id);

        entityManager.createNativeQuery(
                        "DELETE FROM favorites WHERE slope_id = :id"
                )
                .setParameter("id", id)
                .executeUpdate();

        slope.getLifts().clear();

        slopeRepository.delete(slope);
    }

    private void copyFields(Slope source, Slope target) {

        target.setName(source.getName());
        target.setDifficulty(source.getDifficulty());
        target.setLength(source.getLength());
        target.setElevationDrop(source.getElevationDrop());
        target.setStatus(source.getStatus());
        target.setDescription(source.getDescription());
    }
}