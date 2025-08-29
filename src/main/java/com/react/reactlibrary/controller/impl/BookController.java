package com.react.reactlibrary.controller.impl;

import org.springframework.web.bind.annotation.RestController;
import com.react.reactlibrary.controller.rest.IBookController;
import com.react.reactlibrary.models.Book;
import com.react.reactlibrary.services.BookService;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
public class BookController implements IBookController {

    private final BookService bookService;

    @Override
    public Flux<Book> getLazyBooks(int page, int size) {
        return bookService.getLazyBooks( page, size );
    }
    
}
