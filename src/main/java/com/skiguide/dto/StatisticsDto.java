package com.skiguide.dto;

import java.math.BigDecimal;
import java.util.List;

public record StatisticsDto(

        long totalSlopes,
        long openSlopes,
        long closedSlopes,
        long maintenanceSlopes,

        long totalLifts,
        long openLifts,
        long closedLifts,
        long maintenanceLifts,

        long totalLength,
        double averageLength,
        double openSlopePercent,

        long totalTariffs,
        double averagePrice,
        BigDecimal minPrice,
        BigDecimal maxPrice,

        List<String> difficultyLabels,
        List<Long> difficultyCounts,

        List<String> liftStatusLabels,
        List<Long> liftStatusCounts,

        List<String> weatherLabels,
        List<Double> temperatures,
        List<Integer> snowDepths,

        List<String> popularSlopeLabels,
        List<Long> popularSlopeCounts

) {
}