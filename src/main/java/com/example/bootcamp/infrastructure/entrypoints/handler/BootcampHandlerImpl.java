package com.example.bootcamp.infrastructure.entrypoints.handler;

import com.example.bootcamp.domain.api.BootcampServicePort;
import com.example.bootcamp.domain.enums.BootcampSortBy;
import com.example.bootcamp.domain.enums.SortDirection;
import com.example.bootcamp.domain.enums.TechnicalMessage;
import com.example.bootcamp.domain.exceptions.BusinessException;
import com.example.bootcamp.domain.model.BootcampPageQuery;
import com.example.bootcamp.infrastructure.entrypoints.dto.BootcampDTO;
import com.example.bootcamp.infrastructure.entrypoints.mapper.BootcampMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Locale;


@Component
@RequiredArgsConstructor
public class BootcampHandlerImpl {

    private final BootcampServicePort bootcampServicePort;
    private final BootcampMapper bootcampMapper;

    public Mono<ServerResponse> registerBootcamp(ServerRequest request) {
        return request.bodyToMono(BootcampDTO.class)
                .flatMap(dto -> bootcampServicePort.registerBootcamp(
                        dto.getName(),
                        dto.getDescription(),
                        dto.getLaunchDate(),
                        dto.getDuration(),
                        dto.getCapabilityIds()
                ))
                .map(bootcampMapper::toDto)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }

    public Mono<ServerResponse> listBootcamps(ServerRequest request) {
        int page = Integer.parseInt(request.queryParam("page").orElse("0"));
        int size = Integer.parseInt(request.queryParam("size").orElse("10"));
        BootcampSortBy sortBy = parseSortBy(request.queryParam("sortBy").orElse("name"));
        SortDirection direction = parseDirection(request.queryParam("direction").orElse("asc"));

        BootcampPageQuery query = new BootcampPageQuery(page, size, sortBy, direction);

        return bootcampServicePort.listBootcamps(query)
                .map(pageModel -> pageModel.map(bootcampMapper::toListItemDto))
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }

    private BootcampSortBy parseSortBy(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "name" -> BootcampSortBy.NAME;
            case "capabilitycount" -> BootcampSortBy.CAPABILITY_COUNT;
            default -> throw new BusinessException(TechnicalMessage.INVALID_SORT_BY);
        };
    }

    private SortDirection parseDirection(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "asc" -> SortDirection.ASC;
            case "desc" -> SortDirection.DESC;
            default -> throw new BusinessException(TechnicalMessage.INVALID_SORT_DIRECTION);
        };
    }
}
