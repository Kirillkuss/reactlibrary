package com.react.reactlibrary.security.handler;

import java.net.URI;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.server.WebFilterExchange;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import com.react.reactlibrary.redis.models.Session;
import com.react.reactlibrary.redis.repositories.SessionRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class LibraryReactAuthenticationSuccessHandler implements ServerAuthenticationSuccessHandler {

    private final SessionRepository sessionRepository;
    private final ReactiveRedisTemplate<String, Session> reactiveRedisTemplate;

    @PostConstruct
    public void init(){
        /**
         * Delete all session users
         */
        log.info(" Delete all session! ");
        sessionRepository.deleteAll();
        reactiveRedisTemplate.keys("*").flatMap( keys -> {
            return reactiveRedisTemplate.delete( keys );
        }).subscribe();
    }

    private String username;

    @Override
    public Mono<Void> onAuthenticationSuccess(WebFilterExchange webFilterExchange, Authentication authentication) {
         
        ServerWebExchange exchange = webFilterExchange.getExchange();
                          exchange.getAttributes().remove("error");
        String role = authentication.getAuthorities()
                                    .stream()
                                    .map(GrantedAuthority::getAuthority)
                                    .findFirst()
                                    .orElse("");
        String redirectUrl = role.equals("ROLE_USER") ? "/react/webjars/swagger-ui/index.html" : "/react/app/index.html";
                          exchange.getResponse().setStatusCode( HttpStatus.FOUND ); 
                          exchange.getResponse().getHeaders().setLocation( URI.create( redirectUrl ));
                          
        return exchange.getSession().flatMap( session -> {
            System.out.println( session.getId() );
            return Mono.defer( () -> {
                if( sessionRepository.findById(  authentication.getName() ).isEmpty()){
                    username = (session != null) ? (String) session.getAttribute("library_user_name") : null; 
                    sessionRepository.save( new Session( session.getId(), Session.SessionType.AUTHENTICATED, username, 0 ));
                    return exchange.getResponse().setComplete();
                 }else{
                    System.out.println( "323 >>  " );
                           exchange.getResponse().getCookies().add( "authentication", ResponseCookie.from( "name", authentication.getName() ).build());
                           exchange.getResponse().setStatusCode( HttpStatus.FOUND );
                           exchange.getResponse().getHeaders().setLocation( URI.create( "/react/finish-session" ));
                    return exchange.getResponse().setComplete();
                 }
            });
        });
    }
    
}
