package com.example.bootcamp.infrastructure.entrypoints.handler;

import com.example.bootcamp.domain.api.BootcampServicePort;
import com.example.bootcamp.domain.enums.BootcampSortBy;
import com.example.bootcamp.domain.enums.SortDirection;
import com.example.bootcamp.domain.enums.TechnicalMessage;
import com.example.bootcamp.domain.exceptions.BusinessException;
import com.example.bootcamp.domain.model.BootcampPageQuery;
import com.example.bootcamp.infrastructure.entrypoints.dto.RegisterBootcampCommandDTO;
import com.example.bootcamp.infrastructure.entrypoints.mapper.BootcampMapper;
import com.example.bootcamp.infrastructure.entrypoints.util.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Locale;
import java.util.UUID;

import static com.example.bootcamp.infrastructure.entrypoints.util.Constants.PARAM_IDS;


@Component
@RequiredArgsConstructor
public class BootcampHandlerImpl {

    private final BootcampServicePort bootcampServicePort;
    private final BootcampMapper bootcampMapper;


    public Mono<ServerResponse> registerBootcamp(ServerRequest request) {
        return request.bodyToMono(RegisterBootcampCommandDTO.class)
                .map(bootcampMapper::toCommand)
                .flatMap(bootcampServicePort::registerBootcamp)
                .map(bootcampMapper::toDto)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }

    public Mono<ServerResponse> deleteBootcamp(ServerRequest request) {
        UUID id = UUID.fromString(request.pathVariable(PARAM_IDS));

        return bootcampServicePort.deleteBootcamp(id)
                .then(ServerResponse.noContent().build());
    }

    public Mono<ServerResponse> listBootcamps(ServerRequest request) {
        int page = Integer.parseInt(request.queryParam(Constants.PARAM_PAGE).orElse(Constants.DEFAULT_PAGE));
        int size = Integer.parseInt(request.queryParam(Constants.PARAM_SIZE).orElse(Constants.DEFAULT_SIZE));
        BootcampSortBy sortBy = parseSortBy(request.queryParam(Constants.PARAM_SORT_BY).orElse(Constants.DEFAULT_SORT_BY));
        SortDirection direction = parseDirection(request.queryParam(Constants.PARAM_DIRECTION).orElse(Constants.DEFAULT_DIRECTION));

        BootcampPageQuery query = new BootcampPageQuery(page, size, sortBy, direction);

        return bootcampServicePort.listBootcamps(query)
                .map(pageModel -> pageModel.map(bootcampMapper::toListItemDto))
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }

    public Mono<ServerResponse> getBootcampById(ServerRequest request) {
        UUID id = UUID.fromString(request.pathVariable("id"));

        return bootcampServicePort.getBootcampById(id)
                .map(bootcampMapper::toDto)
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }

    private BootcampSortBy parseSortBy(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case Constants.NAME -> BootcampSortBy.NAME;
            case Constants.CAPABILITY_COUNT_ -> BootcampSortBy.CAPABILITY_COUNT;
            default -> throw new BusinessException(TechnicalMessage.INVALID_SORT_BY);
        };
    }

    private SortDirection parseDirection(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case Constants.DIRECTION_ASC -> SortDirection.ASC;
            case Constants.DIRECTION_DESC -> SortDirection.DESC;
            default -> throw new BusinessException(TechnicalMessage.INVALID_SORT_DIRECTION);
        };
    }
}
