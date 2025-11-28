package org.example.reactive_sse_crud.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${mockaroo.api.url}")
    private String mockarooApiUrl;

    @Value("${mockaroo.api.key}")
    private String mockarooApiKey;

    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        String fullUrl = mockarooApiUrl + "?key=" + mockarooApiKey;
        return builder.baseUrl(fullUrl).build();
    }
}

