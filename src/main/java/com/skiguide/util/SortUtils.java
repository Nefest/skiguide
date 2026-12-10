package com.skiguide.util;

import org.springframework.data.domain.Sort;

import java.util.Set;

public final class SortUtils {

    private SortUtils() {
    }

    public static Sort createSort(
            String sortBy,
            String direction,
            Set<String> allowedFields,
            String defaultField
    ) {

        String field = allowedFields.contains(sortBy)
                ? sortBy
                : defaultField;

        Sort.Direction sortDirection =
                "desc".equalsIgnoreCase(direction)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        return Sort.by(sortDirection, field);
    }
}