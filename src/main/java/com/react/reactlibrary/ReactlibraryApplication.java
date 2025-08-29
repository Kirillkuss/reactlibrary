package com.react.reactlibrary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import lombok.extern.slf4j.Slf4j;

//http://localhost:8070/react/webjars/swagger-ui/index.html
//http://localhost:8070/react/login
@Slf4j
@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "WebFlux API",
        version = "1.0",
        description = "WebFlux API Documentation"
    )
)
@EnableScheduling
public class ReactlibraryApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReactlibraryApplication.class, args);
		log.info("Reactlibrary start!");
		
	}

}
