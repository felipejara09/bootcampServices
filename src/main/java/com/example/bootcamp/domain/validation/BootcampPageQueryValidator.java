package com.example.bootcamp.domain.validation;

import com.example.bootcamp.domain.enums.TechnicalMessage;
import com.example.bootcamp.domain.exceptions.BusinessException;
import com.example.bootcamp.domain.model.BootcampPageQuery;
import reactor.core.publisher.Mono;

public final class BootcampPageQueryValidator {

    private BootcampPageQueryValidator() {
        throw new IllegalStateException("Utility class");
    }

    public static Mono<BootcampPageQuery> validate(BootcampPageQuery query) {
        if (query.page() < 0) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_PAGE_NUMBER));
        }

        if (query.size() <= 0) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_PAGE_SIZE));
        }

        return Mono.just(query);
    }
}
