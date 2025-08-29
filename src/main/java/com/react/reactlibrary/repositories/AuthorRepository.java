package com.react.reactlibrary.repositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import com.react.reactlibrary.models.Author;
import reactor.core.publisher.Flux;

@Repository
public interface AuthorRepository extends ReactiveCrudRepository<Author, Long> {

    Flux<Author> findAllBy( Pageable pageable );
    
}
