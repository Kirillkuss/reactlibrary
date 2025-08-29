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

@Table(name = "lib_cards")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class Card implements Serializable{

    @Id                                                  private Long id;
    @Column( name = "lu_date" )                          private LocalDateTime luDate;
    @Column( name = "create_date" )                      private LocalDateTime createDate;
    @Column( name = "finish_date" )                      private LocalDateTime finishDate;
    @Column( name = "isopen")                            private Boolean isopen;
    @Column( name = "user_id")                           private Long userId;
    
}
