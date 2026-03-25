package com.example.bootcamp.infrastructure.adapters.persistenceadapter;


import com.example.bootcamp.domain.model.BootcampListItemFlat;
import com.example.bootcamp.domain.model.BootcampPageQuery;
import com.example.bootcamp.domain.model.PageModel;
import com.example.bootcamp.domain.spi.BootcampQueryPort;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.query.BootcampQuerySqlBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class BootcampQueryAdapter implements BootcampQueryPort {

    private final DatabaseClient databaseClient;

    @Override
    public Mono<PageModel<BootcampListItemFlat>> findPage(BootcampPageQuery query) {
        int offset = query.page() * query.size();
        String dataSql = BootcampQuerySqlBuilder.buildFindPageSql(query);
        String countSql = "SELECT COUNT(*) AS total FROM bootcamps";

        Mono<Long> totalMono = databaseClient.sql(countSql)
                .map((row, metadata) -> row.get("total", Long.class))
                .one()
                .defaultIfEmpty(0L);

        Mono<List<BootcampListItemFlat>> contentMono = databaseClient.sql(dataSql)
                .bind("limit", query.size())
                .bind("offset", offset)
                .map((row, metadata) -> new BootcampListItemFlat(
                        row.get("id", UUID.class),
                        row.get("name", String.class),
                        row.get("description", String.class),
                        row.get("launch_date", LocalDate.class),
                        row.get("duration", Integer.class),
                        row.get("capability_count", Long.class).intValue()
                ))
                .all()
                .collectList();

        return Mono.zip(totalMono, contentMono)
                .map(tuple -> buildPage(query, tuple.getT1(), tuple.getT2()));
    }

    private PageModel<BootcampListItemFlat> buildPage(
            BootcampPageQuery query,
            long totalElements,
            List<BootcampListItemFlat> content
    ) {
        if (totalElements == 0) {
            return PageModel.empty(query.page(), query.size());
        }

        int totalPages = (int) Math.ceil((double) totalElements / query.size());
        boolean first = query.page() == 0;
        boolean last = query.page() >= totalPages - 1;

        return new PageModel<>(
                content,
                query.page(),
                query.size(),
                totalElements,
                totalPages,
                first,
                last
        );
    }
}
