package com.react.reactlibrary.services;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.react.reactlibrary.models.Author;
import com.react.reactlibrary.repositories.AuthorRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class AuthorService {
    
    private final AuthorRepository authorRepository;

    public Flux<Author> getLazyAuthors( int page, int size ){
        return authorRepository.findAllBy(PageRequest.of( page - 1, size ));
    }

}
