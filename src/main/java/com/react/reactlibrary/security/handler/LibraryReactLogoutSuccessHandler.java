package com.react.reactlibrary.security.handler;

import java.net.URI;

import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisKeyExpiredEvent;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.server.WebFilterExchange;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.react.reactlibrary.redis.models.Session;
import com.react.reactlibrary.redis.models.Session.SessionType;
import com.react.reactlibrary.redis.repositories.SessionRepository;
import com.react.reactlibrary.response.UserResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class LibraryReactLogoutSuccessHandler implements ServerLogoutSuccessHandler {

    private final SessionRepository sessionRepository;

    @Override
    public Mono<Void> onLogoutSuccess( WebFilterExchange webFilterExchange, Authentication authentication ) {
        ServerWebExchange exchange = webFilterExchange.getExchange();
        UserResponse userResponse = (UserResponse) authentication.getPrincipal();
        sessionRepository.deleteByUsernameAndType( userResponse.login(), SessionType.AUTHENTICATED );
        log.info( "Delete session for user: " + userResponse.login() );
        exchange.getResponse().setStatusCode(HttpStatus.FOUND);
        exchange.getResponse().getHeaders().setLocation(URI.create("/react/login")); 
        return exchange.getResponse().setComplete();
    }

    @EventListener
    public void handleRedisKeyExpiredEvent(RedisKeyExpiredEvent<Session> event) {
        Session expiredSession = (Session) event.getValue();
        if (expiredSession != null) {
            String sessionId = expiredSession.getSessionId();
            log.info("Session expired: {}", expiredSession);
        }
    }
    
}
