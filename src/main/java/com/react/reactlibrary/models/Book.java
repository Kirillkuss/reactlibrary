package com.react.reactlibrary.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Table(name = "lib_books")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class Book implements Serializable {

    @Id                                                  private Long id;
    @Column( name = "lu_date" )                          private LocalDateTime luDate;
    @Column( name = "name_book")                         private String nameBook;
    @Column( name = "description_book")                  private String descriptionBook;
    @Column( name = "book_number")                       private Long bookNumber;
    @Column( name = "page_book")                         private Long pageBook;
    @Column( name = "author_id")                         private Long authorId;
    
}
