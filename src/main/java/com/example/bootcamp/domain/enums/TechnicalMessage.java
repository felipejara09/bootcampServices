package com.example.bootcamp.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum TechnicalMessage {

    INTERNAL_ERROR("500", "Something went wrong, please try again", ""),
    INTERNAL_ERROR_IN_ADAPTERS("PRC501", "Something went wrong in adapters, please try again", ""),
    INVALID_REQUEST("400", "Bad Request, please verify data", ""),
    INVALID_PAGE_NUMBER("400-20", "Page number must be greater than or equal to 0", "page"),
    INVALID_PAGE_SIZE("400-21", "Page size must be greater than 0", "size"),
    INVALID_SORT_BY("400-22", "Invalid sortBy value", "sortBy"),
    INVALID_SORT_DIRECTION("400-23", "Invalid direction value", "direction"),

    BOOTCAMP_NAME_REQUIRED("400-1", "Bootcamp name is required", "name"),
    BOOTCAMP_DESCRIPTION_REQUIRED("400-2", "Bootcamp description is required", "description"),
    BOOTCAMP_LAUNCH_DATE_REQUIRED("400-3", "Bootcamp launch date is required", "launchDate"),
    BOOTCAMP_DURATION_REQUIRED("400-4", "Bootcamp duration is required", "duration"),
    BOOTCAMP_NAME_TOO_LONG("400-5", "Bootcamp name must not exceed 50 characters", "name"),
    BOOTCAMP_DESCRIPTION_TOO_LONG("400-6", "Bootcamp description must not exceed 90 characters", "description"),
    BOOTCAMP_MIN_CAPABILITIES("400-7", "Bootcamp must have at least 1 capability", "capabilityIds_"),
    BOOTCAMP_MAX_CAPABILITIES("400-8", "Bootcamp must have at most 4 capabilities", "capabilityIds__"),
    BOOTCAMP_DUPLICATED_CAPABILITIES("400-9", "Bootcamp must not contain duplicated capabilities", "capabilityIds___"),
    BOOTCAMP_CAPABILITY_NOT_FOUND("400-10", "One or more capabilities do not exist", "capabilityIds"),
    BOOTCAMP_ALREADY_EXISTS("400-11", "Bootcamp already exists", "name"),
    BOOTCAMP_ID_REQUIRED("400-12", "Bootcamp id is required", "id"),
    BOOTCAMP_NOT_FOUND("404-1", "Bootcamp not found", "id"),
    CAPABILITY_SERVICE_ERROR("503-1", "Capability service is unavailable", "");private final String code;


    private final String message;
    private final String param;
}