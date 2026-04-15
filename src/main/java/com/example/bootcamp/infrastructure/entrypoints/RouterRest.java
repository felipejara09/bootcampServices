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
            ),

            @RouterOperation(
                    path = "/api/v1/bootcamps",
                    method = org.springframework.web.bind.annotation.RequestMethod.GET,
                    beanClass = BootcampHandlerImpl.class,
                    beanMethod = "listBootcamps",
                    operation = @Operation(
                            operationId = "listBootcamps",
                            summary = "List bootcamps",
                            description = "Returns a paginated list of bootcamps with their capabilities and technologies",
                            parameters = {
                                    @io.swagger.v3.oas.annotations.Parameter(name = "page", example = "0"),
                                    @io.swagger.v3.oas.annotations.Parameter(name = "size", example = "10"),
                                    @io.swagger.v3.oas.annotations.Parameter(name = "sortBy", example = "name"),
                                    @io.swagger.v3.oas.annotations.Parameter(name = "direction", example = "asc")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Bootcamps retrieved successfully"),
                                    @ApiResponse(responseCode = "400", description = "Invalid query parameters")
                            }
                    )
            ),

            @RouterOperation(
                    path = "/api/v1/bootcamps/{id}",
                    method = org.springframework.web.bind.annotation.RequestMethod.DELETE,
                    beanClass = BootcampHandlerImpl.class,
                    beanMethod = "deleteBootcamp",
                    operation = @Operation(
                            operationId = "deleteBootcamp",
                            summary = "Delete bootcamp",
                            description = "Deletes a bootcamp and its associated capabilities and technologies if they are not used by other bootcamps",
                            parameters = {
                                    @io.swagger.v3.oas.annotations.Parameter(
                                            name = "id",
                                            description = "Bootcamp ID",
                                            required = true
                                    )
                            },
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Bootcamp deleted successfully"),
                                    @ApiResponse(responseCode = "404", description = "Bootcamp not found"),
                                    @ApiResponse(responseCode = "503", description = "Capability service unavailable")
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> routerFunction(BootcampHandlerImpl handler) {
        return route()
                .POST("/api/v1/bootcamps", handler::registerBootcamp)
                .GET("/api/v1/bootcamps", handler::listBootcamps)
                .DELETE("/api/v1/bootcamps/{id}", handler::deleteBootcamp)
                .GET("/api/v1/bootcamps/{id}", handler::getBootcampById)
                .build();
    }
}