package com.react.reactlibrary.services;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.react.reactlibrary.repositories.BookRepository;
import com.react.reactlibrary.repositories.CardRecordRepository;
import com.react.reactlibrary.repositories.CardRepository;
import com.react.reactlibrary.repositories.UserRepository;
import com.react.reactlibrary.response.BookResponse;
import com.react.reactlibrary.response.RecordReponse;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class RecordService {
    
    private final CardRecordRepository cardRecordRepository;
    private final BookRepository bookRepository;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    /**
     * Ленивая загрузка об информации о выдачи книгах
     * @param page - странциа
     * @param size - размер
     * @return Flux RecordReponse
     */
    public Flux<RecordReponse> getLazyRecords( int page, int size  ){
        return cardRecordRepository.findAllBy( PageRequest.of( page - 1, size ))
            .flatMap(record -> {
                return bookRepository.findById( record.getBookId() )
                    .flatMap( book -> {
                        return cardRepository.findById( record.getCardId() )
                            .flatMap(card -> {
                                return userRepository.findById( card.getUserId() )
                                    .map( user -> new RecordReponse( String.format("%s %s %s", user.getFirstName(), user.getSecondName(), user.getMiddleName()).trim(),
                                                                     record.getCreateDate(),
                                                                     record.getFinishDate(),
                                                                     new BookResponse( book.getLuDate(),
                                                                                       book.getNameBook(),
                                                                                       book.getDescriptionBook(),
                                                                                       book.getBookNumber(),
                                                                                       book.getPageBook() )));
                            });
                    });
            });
    }
}
