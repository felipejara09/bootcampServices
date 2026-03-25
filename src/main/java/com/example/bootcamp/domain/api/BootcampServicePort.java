package com.example.bootcamp.domain.api;

import com.example.bootcamp.domain.model.Bootcamp;
import com.example.bootcamp.domain.model.BootcampListItem;
import com.example.bootcamp.domain.model.BootcampPageQuery;
import com.example.bootcamp.domain.model.PageModel;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BootcampServicePort {
    Mono<Bootcamp> registerBootcamp(
            String name,
            String description,
            LocalDate launchDate,
            Integer duration,
            List<UUID> capabilityIds
    );

    Mono<PageModel<BootcampListItem>> listBootcamps(BootcampPageQuery query);
}
