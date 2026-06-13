package com.justin.pdf_processor.service;

import org.springframework.stereotype.Service;

import com.justin.pdf_processor.model.DocumentCategory;

@Service
public class MockAiService implements AiService {
    
    public String summarize(String text){
        return "PLACE_HOLDER - Summarize";
    }

    public DocumentCategory classify(String text){
        return DocumentCategory.GENERAL;
    }
}
