package com.justin.pdf_processor.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.justin.pdf_processor.repository.DocumentRepository;

@Service
public class PdfService {
    
    private final DocumentRepository docRepo;

    public PdfService(DocumentRepository docRepo){
        this.docRepo = docRepo;
    }

    public String extractText(MultipartFile file) throws IOException{
        byte[] bytes = file.getBytes();
        try(PDDocument doc = Loader.loadPDF(bytes)){
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(doc);
        }
    }

    public byte[] mergeAndSave(List<MultipartFile> files) throws IOException{
        PDFMergerUtility merger = new PDFMergerUtility();
        
        try(PDDocument mergedDoc = new PDDocument()){
            for(MultipartFile file : files){
                byte[] bytes = file.getBytes();
                try(PDDocument source = Loader.loadPDF(bytes)){
                    merger.appendDocument(mergedDoc, source);
                }
            }

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            mergedDoc.save(output);
            return output.toByteArray();
        }
    }
}
