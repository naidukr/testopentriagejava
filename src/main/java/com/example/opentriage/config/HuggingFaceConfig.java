package com.example.opentriage.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HuggingFaceConfig {

    @Value("${huggingface.api-key}")
    private String apiKey;

    @Value("${huggingface.base-url:https://api-inference.huggingface.co}")
    private String baseUrl;

    @Bean
    public RestClient huggingFaceRestClient() {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
