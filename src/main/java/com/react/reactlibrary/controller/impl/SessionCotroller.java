package com.react.reactlibrary.controller.impl;

import java.util.Optional;
import java.util.Map.Entry;
import java.util.List;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpCookie;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.result.view.Rendering;
import org.springframework.web.server.ServerWebExchange;

import com.react.reactlibrary.controller.rest.ISession;
import com.react.reactlibrary.redis.models.Session;
import com.react.reactlibrary.redis.repositories.SessionRepository;
import com.react.reactlibrary.request.DeleteSessionRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Controller
@RequiredArgsConstructor
public class SessionCotroller implements ISession{

    private final ReactiveRedisTemplate<String, Session> reactiveRedisTemplate;
    private final SessionRepository sessionRepository;

    @Override
    public Mono<Rendering> finishSession() {
        return Mono.just(Rendering.view("finish-session").build());
    }

    @Override
    public Mono<Rendering> deleteSession( ServerWebExchange exchange ) {
        String user = exchange.getRequest()
                              .getCookies()
                              .get( "name")
                              .get(0 )
                              .getValue();
        deleteCookies( exchange );
        Optional<Session> session =  sessionRepository.findById( user );
        if ( session.isPresent() ){
            sessionRepository.deleteById( user );
            return reactiveRedisTemplate.delete( "spring:session:sessions:" + session.orElse(null ).getSessionId() )
                .flatMap( del ->{
                    return Mono.just( Rendering.view("finish-session")
                    .modelAttribute("message", "Сессия была завершена!")
                    .build());
                });
        }else{
            return Mono.just( Rendering.view("finish-session")
                             .modelAttribute("error", "Что-то пошло не так!")
                             .build());
        }
    }

    private void deleteCookies( ServerWebExchange exchange ){
        MultiValueMap<String, HttpCookie> cookies = exchange.getRequest().getCookies();
        for ( Entry<String, List<HttpCookie>> cookie : cookies.entrySet()) {
            for ( HttpCookie cookieToBeDeleted : cookie.getValue()) {
                exchange.getResponse()
                        .addCookie( ResponseCookie.from( cookieToBeDeleted.getName(), cookieToBeDeleted.getValue() )
                        .maxAge(0)
                        .build() );
            }
        }
    }
}
