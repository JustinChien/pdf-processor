package com.justin.pdf_processor.dto;

import com.justin.pdf_processor.model.DocumentCategory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassifyResponse {
    
    private Long documentId;
    private String fileName;
    private DocumentCategory category;
}
