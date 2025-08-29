package com.react.reactlibrary.repositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import com.react.reactlibrary.models.CardRecord;
import reactor.core.publisher.Flux;

@Repository
public interface CardRecordRepository extends ReactiveCrudRepository<CardRecord, Long> {

    Flux<CardRecord> findAllBy( Pageable pageable );
    
}
