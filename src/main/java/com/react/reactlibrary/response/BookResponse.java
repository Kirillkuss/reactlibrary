package com.react.reactlibrary.response;

import java.io.Serializable;
import java.time.LocalDateTime;

public record BookResponse( LocalDateTime luDate,
                            String nameBook,
                            String descriptionBook,
                            Long bookNumber,
                            Long pages ) implements Serializable{}