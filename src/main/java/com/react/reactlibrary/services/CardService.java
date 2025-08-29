package com.react.reactlibrary.services;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.react.reactlibrary.repositories.CardRepository;
import com.react.reactlibrary.repositories.UserRepository;
import com.react.reactlibrary.response.CardResponse;
import com.react.reactlibrary.response.UserResponse;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    /**
     * Ленивая загрузка карт пользователй
     * @param page - страница
     * @param size - размер
     * @return Flux CardResponse
     */
    public Flux<CardResponse> getLazyCards(int page, int size) {
        return cardRepository.findAllBy(PageRequest.of(page - 1, size))
            .flatMap(card -> {
                return userRepository.findById( card.getUserId() )
                    .map(user -> new CardResponse( card.getId(),
                                                   card.getCreateDate(),
                                                   card.getFinishDate(),
                                                   card.getIsopen(),
                                                   new UserResponse( user.getLogin(),
                                                                     String.format("%s %s %s", user.getFirstName(), user.getSecondName(), user.getMiddleName()).trim(),
                                                                     user.getEmail(),
                                                                     user.getPhone(),
                                                                     user.getIsOpen(),
                                                                null )
                    ));
            });
    }
    
}
