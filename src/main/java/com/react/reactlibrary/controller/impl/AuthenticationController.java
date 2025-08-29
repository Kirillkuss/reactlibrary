package com.react.reactlibrary.controller.impl;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.reactive.result.view.Rendering;
import org.springframework.web.server.ServerWebExchange;

import com.react.reactlibrary.controller.rest.IAuthentication;
import com.react.reactlibrary.models.User;
import com.react.reactlibrary.request.AuthRequest;
import com.react.reactlibrary.services.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthenticationController  implements IAuthentication {

    private final UserService userService;

    @Override
    public Mono<Rendering> index() {
        return Mono.just( Rendering.view("redirect:/index.html").build());
    }

    @Override
    public Mono<Rendering> login() {
        return Mono.just( Rendering.view( "login").build());
    }

    @Override
    public Mono<Rendering> register() {
        return Mono.just( Rendering.view( "register").build());
    }

    @Override
    public Mono<Rendering> changePassword() {
        return Mono.just( Rendering.view( "change-password").build());
    }

    @Override
    public Mono<Rendering> error() {
        return Mono.just( Rendering.view( "error").build());
    }

    @GetMapping(value = "/securecode")
    public Mono<Rendering> securecode( ) {
        return Mono.just(Rendering.view("securecode").build());
    }

    @PostMapping("/login")
    public Mono<Rendering> login( @ModelAttribute AuthRequest authRequest, ServerWebExchange exchange) {
       return userService.checkAuthUser(authRequest.username(), authRequest.password() )
              .flatMap(user -> {
                return exchange.getSession()
                    .flatMap(session -> {
                        session.getAttributes().put("library_user_name", authRequest.username());
                        return Mono.just(session);
                    })
                    .then(Mono.just(Rendering.redirectTo("securecode").build()));
            })
            .switchIfEmpty(
                Mono.just( Rendering.redirectTo("login")
                    .modelAttribute("error", "Неверный логин или пароль !")
                    .build())
            );
    }



    
}
