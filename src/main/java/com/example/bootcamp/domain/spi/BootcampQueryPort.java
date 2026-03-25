package com.example.bootcamp.domain.spi;

import com.example.bootcamp.domain.model.BootcampListItemFlat;
import com.example.bootcamp.domain.model.BootcampPageQuery;
import com.example.bootcamp.domain.model.PageModel;
import reactor.core.publisher.Mono;

public interface BootcampQueryPort {
    Mono<PageModel<BootcampListItemFlat>> findPage(BootcampPageQuery query);
}
