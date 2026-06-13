package com.justin.pdf_processor.service;

import com.justin.pdf_processor.model.DocumentCategory;

public interface AiService{
    public String summarize(String text);

    public DocumentCategory classify(String text);
}

