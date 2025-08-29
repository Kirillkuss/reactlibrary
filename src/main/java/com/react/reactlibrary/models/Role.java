package com.react.reactlibrary.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Table(name = "lib_roles")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Role implements Serializable{
    
    @Id                                                  private Long id;
    @Column ( name = "lu_date" )                         private LocalDateTime luDate;
    @Column ( name = "name_role" )                       private String nameRole;

    public Role( Long id, String nameRole ){
        this.id = id;
        this.nameRole = nameRole;
    }
}