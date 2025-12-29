package com.spur.config;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAiConfig {

    @Value("${openai.api.key}")
    private String apiKey;

    @Bean
    public OpenAIClient openAIClient() {

//        HttpClient httpClient = HttpClient.Builder().build();
//        ClientOptions options = ClientOptions.builder()
//                .apiKey(apiKey)
//                .httpClient(httpClient)
//                .build();
//
//        return new OpenAIClientImpl(options);

        return OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .build();
    }
}
