package com.skiguide.util;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SortUtilsTest {

    private final Set<String> allowedFields =
            Set.of("name", "length", "status");

    @Test
    void shouldSortAscending() {

        Sort sort = SortUtils.createSort(
                "name",
                "asc",
                allowedFields,
                "name"
        );

        assertTrue(
                sort.getOrderFor("name").isAscending()
        );
    }

    @Test
    void shouldSortDescending() {

        Sort sort = SortUtils.createSort(
                "length",
                "desc",
                allowedFields,
                "name"
        );

        assertTrue(
                sort.getOrderFor("length").isDescending()
        );
    }

    @Test
    void shouldRejectUnknownField() {

        Sort sort = SortUtils.createSort(
                "unknown",
                "asc",
                allowedFields,
                "name"
        );

        assertNotNull(sort.getOrderFor("name"));
        assertNull(sort.getOrderFor("unknown"));
    }

    @Test
    void shouldHandleInvalidDirection() {

        Sort sort = SortUtils.createSort(
                "name",
                "unknown",
                allowedFields,
                "name"
        );

        assertTrue(
                sort.getOrderFor("name").isAscending()
        );
    }
}