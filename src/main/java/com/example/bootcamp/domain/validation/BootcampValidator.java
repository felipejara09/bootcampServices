package com.example.bootcamp.domain.validation;

import com.example.bootcamp.domain.constants.DomainConstants;
import com.example.bootcamp.domain.enums.TechnicalMessage;
import com.example.bootcamp.domain.exceptions.BusinessException;
import com.example.bootcamp.domain.model.Bootcamp;
import reactor.core.publisher.Mono;

public final class BootcampValidator {

    private BootcampValidator() {
        throw new IllegalStateException("Utility class");
    }

    public static Mono<Bootcamp> validate(Bootcamp bootcamp) {

        if (bootcamp.name() == null || bootcamp.name().isBlank()) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_NAME_REQUIRED));
        }

        if (bootcamp.description() == null || bootcamp.description().isBlank()) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_DESCRIPTION_REQUIRED));
        }

        if (bootcamp.launchDate() == null) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_LAUNCH_DATE_REQUIRED));
        }

        if (bootcamp.duration() == null || bootcamp.duration() < DomainConstants.MIN_DURATION_WEEKS) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_DURATION_REQUIRED));
        }

        if (bootcamp.name().length() > DomainConstants.MAX_NAME_LENGTH) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_NAME_TOO_LONG));
        }

        if (bootcamp.description().length() > DomainConstants.MAX_DESCRIPTION_LENGTH) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_DESCRIPTION_TOO_LONG));
        }

        if (bootcamp.capabilityIds() == null || bootcamp.capabilityIds().size() < DomainConstants.MIN_CAPABILITIES) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_MIN_CAPABILITIES));
        }

        if (bootcamp.capabilityIds().size() > DomainConstants.MAX_CAPABILITIES) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_MAX_CAPABILITIES));
        }

        long uniqueCount = bootcamp.capabilityIds().stream().distinct().count();
        if (uniqueCount != bootcamp.capabilityIds().size()) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_DUPLICATED_CAPABILITIES));
        }

        return Mono.just(bootcamp);
    }
}
