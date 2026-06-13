package com.justin.pdf_processor.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.genai.Client;

@Configuration
public class GeminiConfig {

    @Bean
    public Client geminiClient(@Value("${gemini.api.key}") String apiKey){
        return new Client.Builder().apiKey(apiKey).build();
    }
}
