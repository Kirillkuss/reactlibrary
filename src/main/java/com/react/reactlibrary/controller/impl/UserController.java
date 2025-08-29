package com.react.reactlibrary.controller.impl;

import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.web.bind.annotation.RestController;
import com.react.reactlibrary.controller.rest.IUserController;
import com.react.reactlibrary.models.User;
import com.react.reactlibrary.redis.models.Session;
import com.react.reactlibrary.redis.repositories.SessionRepository;
import com.react.reactlibrary.request.CreateUserRequest;
import com.react.reactlibrary.response.UserResponse;
import com.react.reactlibrary.services.UserService;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class UserController implements IUserController {

    private final UserService userService;
    private final SessionRepository sessionRepository;

    @Override
    public Flux<Session> getSessions() {
        Iterable<Session> sessions = sessionRepository.findAll();
        return Flux.fromIterable(sessions);
    }

    @Override
    public Flux<UserResponse> getUsers(int page, int size) {
        return userService.getLazyUsers( page, size );
    }

    @Override
    public Mono<UserResponse> createUser( CreateUserRequest createUserRequest ) {
        return userService.createUser( createUserRequest );
    }


    
}
