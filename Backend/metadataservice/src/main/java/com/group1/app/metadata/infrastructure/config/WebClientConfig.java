package com.group1.app.metadata.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient staffWebClient() {
        return WebClient.builder()
                .baseUrl("https://microservice-dvqh.onrender.com")
                .build();
    }

}