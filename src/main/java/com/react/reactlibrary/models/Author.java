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

@Table(name = "lib_authors")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class Author implements Serializable {


    @Id                                                  private Long id;
    @Column( name = "lu_date" )                          private LocalDateTime luDate;
    @Column( name = "first_name")                        private String firstName;
    @Column( name = "second_name" )                      private String secondName;
    @Column( name = "middle_name" )                      private String middleName;
    @Column( name = "country" )                          private String country;
    
}
