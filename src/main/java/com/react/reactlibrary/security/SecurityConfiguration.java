package com.react.reactlibrary.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import com.react.reactlibrary.security.handler.LibraryReactAuthenticationSuccessHandler;
import com.react.reactlibrary.security.handler.LibraryReactLogoutSuccessHandler;
import com.react.reactlibrary.security.handler.LibraryReactReactAuthenticationFailureHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final LibraryReactAuthenticationSuccessHandler libraryReactAuthenticationSuccessHandler;
    private final LibraryReactReactAuthenticationFailureHandler libraryReactReactAuthenticationFailureHandler;
    private final LibraryReactLogoutSuccessHandler libraryReactLogoutSuccessHandler;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers(  "/login", "/change-password", "/logout", "/register", "/securecode", "/error", "/icon/**", "/css/**").permitAll()
                .pathMatchers("/react/webjars/swagger-ui/index.html", "/react/reactlibrary")
                    .hasAnyAuthority("ROLE_USER", "USER")
                .pathMatchers("/react/api/**", "/react/**", "/react/app/index", "/index.html", "/index", "/*.html")
                    .hasAnyAuthority( "ROLE_ADMIN", "ADMIN", "ROLE_USER", "USER")
                .anyExchange().authenticated())
            .formLogin(formLogin -> formLogin
                .loginPage("/securecode")
                .authenticationSuccessHandler( libraryReactAuthenticationSuccessHandler )
                .authenticationFailureHandler( libraryReactReactAuthenticationFailureHandler )
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessHandler(libraryReactLogoutSuccessHandler)
            )
            .csrf(csrf -> csrf.disable())
            /** .exceptionHandling(exceptionHandling -> 
                exceptionHandling.authenticationEntryPoint((exchange, ex) -> {
                    System.out.println("ex >> " + ex.getMessage());
                    exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.FOUND);
                    exchange.getResponse().getHeaders().setLocation( java.net.URI.create("/login?error"));
                    return exchange.getResponse().setComplete();
                }))*/
            .build();
    }

    /**@Bean
    public SecurityWebFilterChain  securityFilterChain(ServerHttpSecurity  http) throws Exception {
        http.authorizeExchange(authorize -> authorize.pathMatchers("/**", "/reactlibrary", "/reactlibrary/api")
            .permitAll())
            .csrf(csrf -> csrf.disable()); 
        return http.build();
    }*/
    


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }
    
}
