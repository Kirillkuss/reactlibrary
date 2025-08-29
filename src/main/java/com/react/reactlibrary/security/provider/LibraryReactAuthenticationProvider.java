package com.react.reactlibrary.security.provider;
 
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.react.reactlibrary.services.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class LibraryReactAuthenticationProvider implements ReactiveAuthenticationManager{

    private final AuthService authService;  
    private String username;
    

    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {
        return ReactiveSecurityContextHolder.getContext()
                                            .map(SecurityContext::getAuthentication)
                                            .defaultIfEmpty(authentication)
                                            .flatMap(auth -> {
                                                return Mono.deferContextual(context -> {
                                                    if (context.hasKey(ServerWebExchange.class)) {
                                                        ServerWebExchange exchange = context.get(ServerWebExchange.class);
                                                        return exchange.getSession()
                                                            .doOnNext(session -> {
                                                                username = (session != null) ? (String) session.getAttribute("library_user_name") : null;  
                                                            })
                                                            .then(Mono.just(auth));
                                                    }
                                                    return Mono.just(auth);
                                                });
                                            })
                                            .flatMap(auth -> {
                                                String code = authentication.getCredentials().toString();
                                                Integer parsedCode;
                                                try {
                                                    parsedCode = Integer.parseInt(code); 
                                                } catch (NumberFormatException e) {
                                                    return Mono.error(new BadCredentialsException("Invalid code!!!"));
                                                }
                                                return authService.getVerifyTwoFactorAuth( username, parsedCode)
                                                                  .flatMap(foundUser -> {
                                                                    username = null;
                                                                    return Mono.just(new UsernamePasswordAuthenticationToken( foundUser,
                                                                                                                              parsedCode,
                                                                                                                              foundUser.roles()
                                                                                                                                       .stream()
                                                                                                                                       .map( role -> {
                                                                                                                                            return new SimpleGrantedAuthority( "ROLE_" + role );
                                                                                                                                        }).toList() ));
                                                                 });
                                            });
    }
    
}


