package com.react.reactlibrary.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import jakarta.persistence.Column;

@Table(name = "lib_users")
@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User implements Serializable{

    @Id                              private Long          id;
    @Column ( name = "lu_date" )     private LocalDateTime luDate;
    @Column ( name = "login" )       private String        login;
    @Column ( name = "password" )    private String        password;
    @Column ( name = "first_name" )  private String        firstName;
    @Column ( name = "second_name" ) private String        secondName;
    @Column ( name = "middle_name" ) private String        middleName;
    @Column ( name = "email" )       private String        email;
    @Column ( name = "is_open" )     private Boolean       isOpen;
    @Column ( name = "phone" )       private String        phone;
    @Column ( name = "secret" )      private String         secret;
    
}
