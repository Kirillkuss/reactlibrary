package com.react.reactlibrary.services;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.react.reactlibrary.models.Book;
import com.react.reactlibrary.repositories.BookRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public Flux<Book> getLazyBooks( int page, int size ){
        return bookRepository.findAllBy( PageRequest.of( page - 1, size ));
    }
}
