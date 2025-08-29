package com.react.reactlibrary.config.postgres;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

@Configuration
@EnableR2dbcRepositories(basePackages = "com.react.reactlibrary.repositories")
public class PostgresConfig {
    
}
