package com.justin.pdf_processor.service;

import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.justin.pdf_processor.exception.PdfProcessingException;
import com.justin.pdf_processor.model.DocumentCategory;

@Primary
@Service
public class GeminiAiService implements AiService{
    

    private final String modelName;
    private final String summarizePrompt;
    private final String classifyPrompt;

    private final Client client;

    public GeminiAiService(
        @Value("${gemini.api.model}") String modelName,
        @Value("${ai.prompt.summarize}") String summarizePrompt,
        @Value("${ai.prompt.classify}") String classifyPrompt,
        Client client
    ){
        this.modelName = modelName;
        this.summarizePrompt = summarizePrompt;
        this.classifyPrompt = classifyPrompt;
        this.client = client;
    }


    private <T> T executeWithRetry(Supplier<T> apiCall){

        int maxRetries = 3;
        for(int i=0; i<=maxRetries; i++){
            try {
                return apiCall.get();
            } catch (Exception e){
                boolean isRateLimit = e.getMessage()!= null && e.getMessage().contains("429");

                if( !isRateLimit || i==3){
                    throw new PdfProcessingException("Gemini API failed.", e);
                }

                try{
                    Thread.sleep((long)(Math.pow(2,i) * 1000));
                }
                catch (InterruptedException interruptException){
                    Thread.currentThread().interrupt();
                    throw new PdfProcessingException("Retry Interrupted.", interruptException);
                }
            }
        }
        throw new PdfProcessingException("Max retries exceeded");
    }

    public String summarize(String text){

        return executeWithRetry(() -> {
            GenerateContentResponse response = client.models.generateContent(
            modelName, 
            summarizePrompt + text, 
            null
        );

        return response.text();
        });
    }

    public DocumentCategory classify(String text){

        return executeWithRetry(() ->{
            GenerateContentResponse response = client.models.generateContent(
            modelName,
            classifyPrompt + text,
            null
            );

            String result = response.text().trim().toUpperCase();

            try{
                return DocumentCategory.valueOf(result);
            }catch (IllegalArgumentException e){
                throw new PdfProcessingException("AI returned unexpected category: " + result, e);
            }
        });
    }
    
}
