package com.example.bootcamp.infrastructure.entrypoints;

import com.example.bootcamp.infrastructure.entrypoints.dto.BootcampDTO;
import com.example.bootcamp.infrastructure.entrypoints.handler.BootcampHandlerImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterRest {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/v1/bootcamps",
                    method = org.springframework.web.bind.annotation.RequestMethod.POST,
                    beanClass = BootcampHandlerImpl.class,
                    beanMethod = "registerBootcamp",
                    operation = @Operation(
                            operationId = "registerBootcamp",
                            summary = "Register a new bootcamp",
                            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                    required = true,
                                    content = @Content(schema = @Schema(implementation = BootcampDTO.class))
                            ),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Bootcamp created",
                                            content = @Content(schema = @Schema(implementation = BootcampDTO.class))),
                                    @ApiResponse(responseCode = "400", description = "Invalid request"),
                                    @ApiResponse(responseCode = "503", description = "Capability service unavailable")
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> routerFunction(BootcampHandlerImpl handler) {
        return route()
                .POST("/api/v1/bootcamps", handler::registerBootcamp)
                .GET("/api/v1/bootcamps", handler::listBootcamps)
                .build();
    }
}
