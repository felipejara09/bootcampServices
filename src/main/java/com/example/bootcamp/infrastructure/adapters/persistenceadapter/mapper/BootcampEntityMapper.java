package com.example.bootcamp.infrastructure.adapters.persistenceadapter.mapper;


import com.example.bootcamp.domain.model.Bootcamp;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.UUID;


@Mapper(componentModel = "spring")
public interface BootcampEntityMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "launchDate", source = "launchDate")
    @Mapping(target = "duration", source = "duration")
    BootcampEntity toEntity(Bootcamp bootcamp);

    @Mapping(target = "capabilityIds", ignore = true)
    Bootcamp toDomain(BootcampEntity entity);

    default Bootcamp toDomainWithCapabilities(BootcampEntity entity, List<UUID> capabilityIds) {
        return new Bootcamp(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getLaunchDate(),
                entity.getDuration(),
                capabilityIds
        );
    }
}
