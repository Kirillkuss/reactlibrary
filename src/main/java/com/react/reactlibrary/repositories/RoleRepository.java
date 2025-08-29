package com.react.reactlibrary.repositories;

import java.util.List;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import com.react.reactlibrary.models.Role;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface RoleRepository extends ReactiveCrudRepository<Role, Long> {

    @Query("SELECT lr.* FROM lib_roles lr WHERE lr.name_role = :name")
    Mono<Role> findByName( String name );

    @Query("SELECT lr.* FROM lib_roles lr WHERE lr.id IN (:ids)")
    Flux<Role> findRolesByIds( List<Long> ids);

    @Query("SELECT lr.* FROM lib_roles lr WHERE lr.name_role IN (:names)")
    Flux<Role> findRolesByNames( List<String> names );
    
}
