package com.react.reactlibrary.controller.impl;

import org.springframework.web.bind.annotation.RestController;
import com.react.reactlibrary.controller.rest.IAuthorController;
import com.react.reactlibrary.models.Author;
import com.react.reactlibrary.services.AuthorService;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
public class AuthorController implements IAuthorController{
    
    private final AuthorService authorService;

    @Override
    public Flux<Author> getLazyAuthors(int page, int size) {
        return authorService.getLazyAuthors( page, size );
    }

}
