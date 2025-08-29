package com.react.reactlibrary.controller.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.react.reactlibrary.models.CardRecord;
import com.react.reactlibrary.response.BaseError;
import com.react.reactlibrary.response.RecordReponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import reactor.core.publisher.Flux;

@RequestMapping( value = "records")
@Tag(name = "6. Записи", description = "Записи")
    @ApiResponses(value = {
        @ApiResponse( responseCode = "200", description = "Успешно",        content = { @Content( mediaType = "application/json", array = @ArraySchema(schema = @Schema( implementation = CardRecord.class ))) }),
        @ApiResponse( responseCode = "400", description = "Плохой запрос ", content = { @Content( mediaType = "application/json", array = @ArraySchema(schema = @Schema( implementation = BaseError.class ))) }),
        @ApiResponse( responseCode = "500", description = "Ошибка сервера", content = { @Content( mediaType = "application/json", array = @ArraySchema(schema = @Schema( implementation = BaseError.class ))) })
    })
public interface IRecordController {

    @GetMapping(value = "/lazy/{page}/{size}")
    @Operation( description = "Получение списка записей", summary = "Получение списка записей")
    public Flux<RecordReponse> getLazyRecords( int page, int size ) ;
    
}
