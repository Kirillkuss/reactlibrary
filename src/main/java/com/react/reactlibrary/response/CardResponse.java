package com.react.reactlibrary.response;

import java.io.Serializable;
import java.time.LocalDateTime;

public record CardResponse( Long identifaication,
                            LocalDateTime createDate,
                            LocalDateTime finishDate,
                            Boolean isopen,
                            UserResponse user ) implements Serializable{
    
}
