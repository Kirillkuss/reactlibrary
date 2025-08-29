package com.react.reactlibrary.controller.impl;

import org.springframework.web.bind.annotation.RestController;
import com.react.reactlibrary.controller.rest.IRecordController;
import com.react.reactlibrary.models.CardRecord;
import com.react.reactlibrary.response.RecordReponse;
import com.react.reactlibrary.services.RecordService;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
public class RecordController implements IRecordController {

    private final RecordService recordService;

    @Override
    public Flux<RecordReponse> getLazyRecords(int page, int size) {
        return recordService.getLazyRecords(page, size);
    }
    
}
