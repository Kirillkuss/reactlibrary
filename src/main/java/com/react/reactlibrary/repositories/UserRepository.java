package com.react.reactlibrary.repositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import com.react.reactlibrary.models.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends ReactiveCrudRepository<User, Long>{

    @Query("Select u.* from lib_users u where u.login = :login")
    Mono<User> findByLogin( String login );

    @Query( "SELECT u.* from lib_users u where u.email = :email")
    Mono<User> findByEmail( String email);

    @Query( "SELECT u.* from lib_users u where u.phone = :phone")
    Mono<User> findByPhone( String phone );
    
    Flux<User> findAllBy( Pageable pageable );
}
