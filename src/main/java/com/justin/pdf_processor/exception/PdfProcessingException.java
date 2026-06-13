package com.justin.pdf_processor.exception;

public class PdfProcessingException extends RuntimeException{
    
    public PdfProcessingException(String message){
        super(message);
    }

    public PdfProcessingException(String message, Throwable exception){
        super(message, exception);
    }
}
