package com.skiguide.entity;

import com.skiguide.entity.enums.Difficulty;
import com.skiguide.entity.enums.ObjectStatus;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "slopes")
public class Slope {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Введите название трассы")
    @Column(nullable = false, unique = true)
    private String name;

    @NotNull(message = "Выберите сложность")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficulty difficulty;

    @Positive(message = "Длина должна быть больше нуля")
    @Column(nullable = false)
    private int length;

    @PositiveOrZero
    @Column(nullable = false)
    private int elevationDrop;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ObjectStatus status = ObjectStatus.CLOSED;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToMany
    @JoinTable(
            name = "slope_lifts",
            joinColumns = @JoinColumn(name = "slope_id"),
            inverseJoinColumns = @JoinColumn(name = "lift_id")
    )
    private Set<Lift> lifts = new HashSet<>();

    public Set<Lift> getLifts() {
        return lifts;
    }

    public void setLifts(Set<Lift> lifts) {
        this.lifts = lifts;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ObjectStatus getStatus() {
        return status;
    }

    public void setStatus(ObjectStatus status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public int getElevationDrop() {
        return elevationDrop;
    }

    public void setElevationDrop(int elevationDrop) {
        this.elevationDrop = elevationDrop;
    }

    public Slope() {
    }
}