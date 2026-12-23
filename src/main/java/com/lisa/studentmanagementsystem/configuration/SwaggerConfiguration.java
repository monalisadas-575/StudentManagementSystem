package com.lisa.studentmanagementsystem.configuration;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguration {

    public OpenAPI MySpringBootSwaggerDemo(){
        return new OpenAPI()
                .info(new Info().title("Sample Programme for Swagger configuration with SpringBoot")
                        .description("It is a demo project to show Swagger configuration with SpringBoot "+
                                "where entire Configuration of OPEN API Swagger is used to display documentation " +
                                "for exposed APIs by my Controller and it's documentation"));

    }
    @Bean
    public ObjectMapper objectMapper(){
        ObjectMapper objectMapper= new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return objectMapper;
    }
}
