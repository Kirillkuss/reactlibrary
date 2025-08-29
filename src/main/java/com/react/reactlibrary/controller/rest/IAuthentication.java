package com.react.reactlibrary.controller.rest;

import reactor.core.publisher.Mono;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.reactive.result.view.Rendering;
import org.springframework.web.server.ServerWebExchange;

import com.react.reactlibrary.request.AuthRequest;

public interface IAuthentication {

    @GetMapping(value = "/index")
    public Mono<Rendering> index();

    @GetMapping(value = "/login")
    public Mono<Rendering> login();

    @GetMapping(value = "/register")
    public Mono<Rendering> register();

    //@GetMapping(value = "/securecode")
    //public Mono<Rendering> securecode();

    @GetMapping(value = "/change-password")
    public Mono<Rendering> changePassword();

    @GetMapping(value = "/error")
    public Mono<Rendering> error();

    /**@PostMapping("/login")
    public Mono<ServerResponse> login( @ModelAttribute AuthRequest authRequest , ServerWebExchange exchange);*/

   // @PostMapping("/login")
    //public Mono<Rendering> login( @ModelAttribute AuthRequest authRequest, ServerWebExchange exchange);

}