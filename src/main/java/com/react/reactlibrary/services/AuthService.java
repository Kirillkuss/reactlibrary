package com.react.reactlibrary.services;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import com.react.reactlibrary.models.User;
import com.react.reactlibrary.repositories.UserRepository;
import com.react.reactlibrary.response.UserResponse;
import com.react.reactlibrary.security.google.GoogleAuthenticationService;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository              userRepository;
    private final UserService                 userService;
    private final GoogleAuthenticationService googleAuthenticationService;

    public Mono<User> verifyTwoFactorAuth(String username, int code) {
        return userRepository.findByLogin(username)
                            .switchIfEmpty(Mono.error(new BadCredentialsException("Invalid username or password!")))
                            .flatMap(user -> {
                                if (user.getSecret() == null || user.getSecret().isBlank()) {
                                    return Mono.error(new BadCredentialsException("2FA not configured for user"));
                                }
                                return googleAuthenticationService.isValid(user.getSecret(), code)
                                    .flatMap(isValid -> {
                                        if (isValid) {
                                            return Mono.just(user);
                                        } else {
                                            return Mono.error(new BadCredentialsException("Invalid code"));
                                        }
                                    });
                            });
    }

    public Mono<UserResponse> getVerifyTwoFactorAuth( String username, int code ){
        return userService.getUserResponse( verifyTwoFactorAuth( username, code ));
    }
}
