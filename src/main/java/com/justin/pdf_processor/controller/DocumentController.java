package com.justin.pdf_processor.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.justin.pdf_processor.exception.PdfProcessingException;
import com.justin.pdf_processor.model.Document;
import com.justin.pdf_processor.repository.DocumentRepository;



@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    
    private final DocumentRepository docRepo;

    public DocumentController(DocumentRepository docRepo){
        this.docRepo = docRepo;
    }

    @GetMapping(value = "")
    @Transactional(readOnly = true)
    public List<Document> getAllDocuments() throws RuntimeException{
        return docRepo.findAll();
    }

    @GetMapping(value = "/{id}")
    public Document getSpecificDocument(@PathVariable Long id) throws PdfProcessingException{
        return docRepo.findById(id)
            .orElseThrow(() -> new PdfProcessingException("Document not found."));
    }
}
