package com.example.bootcamp.infrastructure.entrypoints.mapper;

import com.example.bootcamp.domain.model.Bootcamp;
import com.example.bootcamp.domain.model.BootcampListItem;
import com.example.bootcamp.domain.model.CapabilitySummary;
import com.example.bootcamp.domain.model.TechnologySummary;
import com.example.bootcamp.infrastructure.entrypoints.dto.BootcampDTO;
import com.example.bootcamp.infrastructure.entrypoints.dto.BootcampListItemDTO;
import com.example.bootcamp.infrastructure.entrypoints.dto.CapabilitySummaryDTO;
import com.example.bootcamp.infrastructure.entrypoints.dto.TechnologySummaryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface BootcampMapper {
    BootcampDTO toDto(Bootcamp bootcamp);
    BootcampListItemDTO toListItemDto(BootcampListItem bootcampListItem);
    CapabilitySummaryDTO toCapabilitySummaryDto(CapabilitySummary capabilitySummary);
    TechnologySummaryDTO toTechnologySummaryDto(TechnologySummary technologySummary);
}
