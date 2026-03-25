package com.example.bootcamp.domain.model;

import com.example.bootcamp.domain.enums.BootcampSortBy;
import com.example.bootcamp.domain.enums.SortDirection;

public record BootcampPageQuery(
        int page,
        int size,
        BootcampSortBy sortBy,
        SortDirection direction
) {
}
