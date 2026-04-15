package com.example.bootcamp.infrastructure.entrypoints.mapper;

import com.example.bootcamp.domain.model.*;
import com.example.bootcamp.infrastructure.entrypoints.dto.*;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BootcampMapper {
    BootcampDTO toDto(Bootcamp bootcamp);
    BootcampListItemDTO toListItemDto(BootcampListItem bootcampListItem);
    CapabilitySummaryDTO toCapabilitySummaryDto(CapabilitySummary capabilitySummary);
    TechnologySummaryDTO toTechnologySummaryDto(TechnologySummary technologySummary);
    RegisterBootcampCommand toCommand(RegisterBootcampCommandDTO dto);
}
