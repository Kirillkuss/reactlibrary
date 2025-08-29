package com.react.reactlibrary.repositories;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import com.react.reactlibrary.models.LogEntry;

@Repository
public interface LogEntryRepository extends ReactiveCrudRepository<LogEntry, Long> {
    
}
