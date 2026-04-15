package com.example.bootcamp.domain.api;

import com.example.bootcamp.domain.model.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BootcampServicePort {
    Mono<Bootcamp> registerBootcamp(RegisterBootcampCommand command);

    Mono<PageModel<BootcampListItem>> listBootcamps(BootcampPageQuery query);

    Mono<Void> deleteBootcamp(UUID bootcampId);

    Mono<Bootcamp> getBootcampById(UUID bootcampId);
}
