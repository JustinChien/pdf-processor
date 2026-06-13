package com.justin.pdf_processor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.justin.pdf_processor.model.Document;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    
}
