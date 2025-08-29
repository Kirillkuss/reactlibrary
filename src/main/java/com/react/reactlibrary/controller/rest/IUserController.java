package com.react.reactlibrary.controller.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.react.reactlibrary.models.User;
import com.react.reactlibrary.redis.models.Session;
import com.react.reactlibrary.request.CreateUserRequest;
import com.react.reactlibrary.response.BaseError;
import com.react.reactlibrary.response.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequestMapping( value = "users")
@Tag(name = "1. Пользователи", description = "Пользователи")
    @ApiResponses(value = {
        @ApiResponse( responseCode = "200", description = "Успешно",        content = { @Content( mediaType = "application/json", array = @ArraySchema(schema = @Schema( implementation = UserResponse.class ))) }),
        @ApiResponse( responseCode = "400", description = "Плохой запрос ", content = { @Content( mediaType = "application/json", array = @ArraySchema(schema = @Schema( implementation = BaseError.class ))) }),
        @ApiResponse( responseCode = "500", description = "Ошибка сервера", content = { @Content( mediaType = "application/json", array = @ArraySchema(schema = @Schema( implementation = BaseError.class ))) })
    })
public interface IUserController {

    @GetMapping(value = "/lazy/{page}/{size}")
    @Operation( description = "Получение списка пользователей", summary = "Получение списка пользователей")
    public Flux<UserResponse> getUsers( int page, int size ) ;

    @PostMapping( value = "/create")
    @Operation( description = "Добавление пользователя", summary = "Добавление пользователя")
    public Mono<UserResponse> createUser( @RequestBody CreateUserRequest createUserRequest );

    @GetMapping( value = "/sessions")
    public Flux<Session> getSessions();
    
}
