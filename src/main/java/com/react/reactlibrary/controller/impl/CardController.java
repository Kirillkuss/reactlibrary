package com.react.reactlibrary.controller.impl;

import org.springframework.web.bind.annotation.RestController;
import com.react.reactlibrary.controller.rest.ICardController;
import com.react.reactlibrary.response.CardResponse;
import com.react.reactlibrary.services.CardService;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
public class CardController implements ICardController {
    
    private final CardService cardService;

    @Override
    public Flux<CardResponse> getLazyCards(int page, int size) {
        return cardService.getLazyCards( page, size );
    }
}
