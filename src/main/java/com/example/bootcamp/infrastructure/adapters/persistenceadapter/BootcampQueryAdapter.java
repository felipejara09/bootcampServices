package com.example.bootcamp.infrastructure.adapters.persistenceadapter;


import com.example.bootcamp.domain.enums.SortDirection;
import com.example.bootcamp.domain.model.BootcampListItemFlat;
import com.example.bootcamp.domain.model.BootcampPageQuery;
import com.example.bootcamp.domain.model.PageModel;
import com.example.bootcamp.domain.spi.BootcampQueryPort;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampSummaryEntity;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampSummaryRepository;
import com.example.bootcamp.infrastructure.entrypoints.util.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import reactor.core.publisher.Mono;

import java.util.List;


@RequiredArgsConstructor
public class BootcampQueryAdapter implements BootcampQueryPort {

    private final BootcampSummaryRepository bootcampSummaryRepository;

    @Override
    public Mono<PageModel<BootcampListItemFlat>> findPage(BootcampPageQuery query) {
        PageRequest pageRequest = PageRequest.of(
                query.page(),
                query.size(),
                buildSort(query)
        );

        Mono<Long> totalMono = bootcampSummaryRepository.count();

        Mono<List<BootcampListItemFlat>> contentMono = bootcampSummaryRepository.findAllBy(pageRequest)
                .map(this::toFlatModel)
                .collectList();

        return Mono.zip(totalMono, contentMono)
                .map(tuple -> buildPage(query, tuple.getT1(), tuple.getT2()));
    }

    private BootcampListItemFlat toFlatModel(BootcampSummaryEntity entity) {
        return new BootcampListItemFlat(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getLaunchDate(),
                entity.getDuration(),
                entity.getCapabilityCount() == null ? 0 : entity.getCapabilityCount()
        );
    }

    private Sort buildSort(BootcampPageQuery query) {
        Sort.Direction direction =
                query.direction() == SortDirection.ASC ? Sort.Direction.ASC : Sort.Direction.DESC;

        return switch (query.sortBy()) {
            case NAME -> Sort.by(direction, Constants.DEFAULT_SORT_BY);
            case CAPABILITY_COUNT -> Sort.by(direction, Constants.CAPABILITY_COUNT_)
                    .and(Sort.by(Sort.Direction.ASC, Constants.NAME));
        };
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