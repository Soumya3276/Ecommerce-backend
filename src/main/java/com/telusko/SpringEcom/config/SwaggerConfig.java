package com.telusko.SpringEcom.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.Arrays;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI myCustomConfig(){
        return new OpenAPI()
                .info(
                        new Info().title("Ecommerce app APIs")
                                .description("By Soumya"))
                .servers(Arrays.asList(
                        new Server().url("http://localhost:8080").description("local"),
                        new Server().url("http://localhost:8081").description("live")
                        ))
                .tags(Arrays.asList(
                        new Tag().name("Hello APIs"),
                        new Tag().name("Order APIs"),
                        new Tag().name("Product APIs")
                        ));
    }
}
