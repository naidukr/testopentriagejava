package com.example.opentriage.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openTriageOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("OpenTriage API")
                .description("""
                    REST API for disaster ticket triage using the **naidukr/opentriage** model — a Phi-2 (2.7B) \
                    model distilled from Llama-2-70b for real-time emergency response classification.
                    
                    Classifies tickets by **severity** (Critical/High/Medium/Low), **priority** \
                    (Immediate/Urgent/Priority/Normal/Low), **disaster category**, and routes to the \
                    appropriate **response department**.
                    """)
                .version("1.0.0")
                .license(new License().name("MIT")));
    }
}
