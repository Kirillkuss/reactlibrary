package com.react.reactlibrary.response;

import java.io.Serializable;
import java.time.LocalDateTime;

public record RecordReponse( String user,
                             LocalDateTime createDate,
                             LocalDateTime finishDate,
                             BookResponse book ) implements Serializable {
    
}
