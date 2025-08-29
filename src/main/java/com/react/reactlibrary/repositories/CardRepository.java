package com.react.reactlibrary.repositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import com.react.reactlibrary.models.Card;
import reactor.core.publisher.Flux;

@Repository
public interface CardRepository extends ReactiveCrudRepository<Card, Long> {

    Flux<Card> findAllBy( Pageable pageable );
    
}
