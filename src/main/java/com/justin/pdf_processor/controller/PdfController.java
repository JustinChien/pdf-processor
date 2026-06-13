package com.justin.pdf_processor.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.justin.pdf_processor.dto.ClassifyResponse;
import com.justin.pdf_processor.dto.SummaryResponse;
import com.justin.pdf_processor.model.Document;
import com.justin.pdf_processor.model.DocumentCategory;
import com.justin.pdf_processor.repository.DocumentRepository;
import com.justin.pdf_processor.service.AiService;
import com.justin.pdf_processor.service.PdfService;

@RestController
@RequestMapping("/api/pdf")
public class PdfController {
    
    private final PdfService pdfService;
    private final AiService aiService;
    private final DocumentRepository docRepo;

    public PdfController(PdfService pdfService, AiService aiService, DocumentRepository docRepo){
        this.pdfService = pdfService;
        this.aiService = aiService;
        this.docRepo = docRepo;
    }

    @PostMapping(value = "/merge", produces = "application/pdf")
    public byte[] merge(@RequestParam List<MultipartFile> files) throws IOException{
        return pdfService.mergeAndSave(files);
    }

    @PostMapping(value = "/summarize")
    public SummaryResponse summarize(@RequestParam MultipartFile file) throws IOException{
        String text = pdfService.extractText(file);
        String summary = aiService.summarize(text);

        Document saved = docRepo.save(
            Document.builder()
                    .fileName(file.getOriginalFilename())
                    .originalText(text)
                    .summary(summary)
                    .build()
        );

        return SummaryResponse.builder()
                            .documentId(saved.getId())
                            .fileName(saved.getFileName())
                            .summary(summary)
                            .build();
    }

    @PostMapping(value = "/classify")
    public ClassifyResponse classify(@RequestParam MultipartFile file) throws IOException{
        String text = pdfService.extractText(file);
        DocumentCategory category = aiService.classify(text);

        Document saved = docRepo.save(
            Document.builder()
                    .fileName(file.getOriginalFilename()) 
                    .originalText(text)
                    .category(category)
                    .build()
        );

        return ClassifyResponse.builder()
                            .documentId(saved.getId())
                            .fileName(saved.getFileName())
                            .category(category)
                            .build();
    }
}
