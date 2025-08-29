package com.react.reactlibrary.models;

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

@Table(name = "lib_logs")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class LogEntry {

    @Id                                                                         private Long id;
    @Column( name = "server_time", nullable = false, updatable = false)         private LocalDateTime serverTime;
    @Column( name = "log_level", nullable = false, length = 10)                 private String level;
    @Column( name = "logger", length = 255)                                     private String logger;  
    @Column( name = "log_message", nullable = false, columnDefinition = "TEXT") private String message;
    @Column( name = "exception", columnDefinition = "TEXT")                     private String exception;  
    @Column( name = "username", length = 100)                                   private String username;  
    @Column( name = "request_method", length = 10)                              private String requestMethod; 
    @Column( name = "request_uri", length = 255)                                private String requestUri; 
    @Column( name = "response_status")                                          private Integer responseStatus; 
    @Column( name = "execute_time")                                             private Long executeTime;
}