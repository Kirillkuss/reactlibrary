package com.react.reactlibrary.controller.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.reactive.result.view.Rendering;
import org.springframework.web.server.ServerWebExchange;
import com.react.reactlibrary.request.DeleteSessionRequest;
import reactor.core.publisher.Mono;

public interface ISession {

    @GetMapping("/finish-session")
    public Mono<Rendering> finishSession();

    @PostMapping("finish-session")
    public Mono<Rendering> deleteSession( ServerWebExchange exchange );
    
}