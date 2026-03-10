package com.group1.platform.config;

import com.group1.platform.logging.RequestIdWebClientFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClient() {

        return WebClient.builder()
                .filter(RequestIdWebClientFilter.propagateRequestId())
                .build();
    }
}