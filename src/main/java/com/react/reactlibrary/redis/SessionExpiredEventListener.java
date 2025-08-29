package com.react.reactlibrary.redis;

import java.util.List;
import java.util.Map.Entry;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.RedisKeyExpiredEvent;
import org.springframework.http.HttpCookie;
import org.springframework.http.ResponseCookie;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.result.view.Rendering;
import org.springframework.web.server.ServerWebExchange;

import com.react.reactlibrary.redis.models.Session;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class SessionExpiredEventListener {

    private final ReactiveRedisTemplate<String, Session> reactiveRedisTemplate;


    @EventListener
    public void handleRedisKeyExpiredEvent(RedisKeyExpiredEvent<Session> event) {
        Session expiredSession = (Session) event.getValue();
        if (expiredSession != null) {
            //deleteCookies( exchange );
            String sessionId = expiredSession.getSessionId();
            log.info("Session expired: {}", expiredSession);
            reactiveRedisTemplate.delete( "spring:session:sessions:" + expiredSession.getSessionId() ).subscribe();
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