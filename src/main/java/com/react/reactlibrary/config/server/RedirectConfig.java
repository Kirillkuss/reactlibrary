package com.react.reactlibrary.config.server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Configuration
public class RedirectConfig {

    @Bean
    @Order(Integer.MIN_VALUE)
    public WebFilter reactPathRedirectFilter() {
        return (ServerWebExchange exchange, WebFilterChain chain) -> {
            String path = exchange.getRequest().getPath().value();
            if ( path.startsWith("/")) {
                return chain.filter(exchange)
                            .onErrorResume(throwable -> {
                                if (isNotFoundError(throwable)) {
                                    return redirectToIndex(exchange);
                                }
                                return Mono.error(throwable);
                            })
                            .then(Mono.defer(() -> {
                                if ( exchange.getResponse().getStatusCode() == HttpStatus.NOT_FOUND) {
                                    return redirectToIndex( exchange );
                                }
                                return Mono.empty();
                            }));
            }
        
            return chain.filter(exchange);
        };
    }

    private Mono<Void> redirectToIndex(ServerWebExchange exchange) {
        return Mono.fromRunnable(() -> {
            exchange.getResponse().setStatusCode(HttpStatus.MOVED_PERMANENTLY);
            exchange.getResponse().getHeaders().setLocation(
                exchange.getRequest().getURI().resolve("/react/app/index.html")
            );
        });
    }

    private boolean isNotFoundError(Throwable throwable) {
        return throwable instanceof org.springframework.web.server.ResponseStatusException rse && rse.getStatusCode() == HttpStatus.NOT_FOUND;
    }
}