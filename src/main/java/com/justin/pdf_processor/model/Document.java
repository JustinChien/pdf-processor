package com.justin.pdf_processor.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name = "documents")
public class Document{
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false)
    private String fileName;

    @Column (columnDefinition = "TEXT")
    private String originalText;

    @Column (columnDefinition = "TEXT")
    private String summary;

    @Enumerated(EnumType.STRING)
    private DocumentCategory category;

    private LocalDateTime createdAt;

    @PrePersist 
    public void prePersist(){
        this.createdAt = LocalDateTime.now();
    }
}