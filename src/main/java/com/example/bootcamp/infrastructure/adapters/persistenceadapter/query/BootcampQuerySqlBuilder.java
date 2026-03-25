package com.example.bootcamp.infrastructure.adapters.persistenceadapter.query;

import com.example.bootcamp.domain.enums.BootcampSortBy;
import com.example.bootcamp.domain.enums.SortDirection;
import com.example.bootcamp.domain.model.BootcampPageQuery;

public final class BootcampQuerySqlBuilder {

    private BootcampQuerySqlBuilder() {
    }

    public static String buildFindPageSql(BootcampPageQuery query) {
        return """
                SELECT b.id,
                       b.name,
                       b.description,
                       b.launch_date,
                       b.duration,
                       COUNT(bc.capability_id) AS capability_count
                FROM bootcamps b
                LEFT JOIN bootcamp_capabilities bc ON b.id = bc.bootcamp_id
                GROUP BY b.id, b.name, b.description, b.launch_date, b.duration
                ORDER BY %s
                LIMIT :limit OFFSET :offset
                """.formatted(buildOrderBy(query.sortBy(), query.direction()));
    }

    private static String buildOrderBy(BootcampSortBy sortBy, SortDirection direction) {
        String dir = direction == SortDirection.ASC ? "ASC" : "DESC";

        return switch (sortBy) {
            case NAME -> "b.name " + dir;
            case CAPABILITY_COUNT -> "COUNT(bc.capability_id) " + dir + ", b.name ASC";
        };
    }
}
