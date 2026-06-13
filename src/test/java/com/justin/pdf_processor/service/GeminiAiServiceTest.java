package com.justin.pdf_processor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

import java.lang.reflect.Field;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.genai.Client;
import com.google.genai.Models;
import com.google.genai.types.GenerateContentResponse;
import com.justin.pdf_processor.exception.PdfProcessingException;
import com.justin.pdf_processor.model.DocumentCategory;

@ExtendWith(MockitoExtension.class)
public class GeminiAiServiceTest {
    
    @Mock
    private Client mockClient;

    @Mock
    private Models mockModels;

    private GeminiAiService service;

    @BeforeEach
    void setUp() throws Exception{
        Field modelsField = Client.class.getDeclaredField("models");
        modelsField.setAccessible(true);
        modelsField.set(mockClient, mockModels);

        service = new GeminiAiService("gemini-model", "Summarize:", "Classify:", mockClient);
    }

    @Test
    void classify_success() throws Exception{
        GenerateContentResponse mockResponse = mock(GenerateContentResponse.class);
        when(mockResponse.text()).thenReturn("TECHNICAL");

        when(mockModels.generateContent(anyString(), anyString(), any())).thenReturn(mockResponse);

        DocumentCategory result = service.classify("some text");
        assertEquals(DocumentCategory.TECHNICAL, result);
    }

    @Test
    void summarize_success() throws Exception {
        GenerateContentResponse mockResponse = mock(GenerateContentResponse.class);
        when(mockResponse.text()).thenReturn("Summary-Result");

        when(mockModels.generateContent(anyString(),anyString(), any())).thenReturn(mockResponse);

        String result = service.summarize("some text");
        assertEquals("Summary-Result", result);
    }

    @Test
    void summarize_retryOnce_thenSuccess() throws Exception{
        GenerateContentResponse mockResponse = mock(GenerateContentResponse.class);
        when(mockResponse.text()).thenReturn("Summary-Result");

        when(mockModels.generateContent(anyString(),anyString(), any()))
                        .thenThrow(new RuntimeException("429 Rate-Limit"))
                        .thenReturn(mockResponse);

        String result = service.summarize("some text");
        assertEquals("Summary-Result", result);
        verify(mockModels, times(2)).generateContent(any(),anyString(),any());
    }

    @Test
    void summarize_maxRetriesExceeded() throws Exception{
        when(mockModels.generateContent(anyString(),anyString(), any()))
                        .thenThrow(new RuntimeException("429 Rate-Limit"))
                        .thenThrow(new RuntimeException("429 Rate-Limit"))
                        .thenThrow(new RuntimeException("429 Rate-Limit"))
                        .thenThrow(new RuntimeException("429 Rate-Limit"));
        
        assertThrows(PdfProcessingException.class, () -> service.summarize("Some text"));
    }

    @Test
    void classify_unexpectedCategory() throws Exception{
        GenerateContentResponse mockResponse = mock(GenerateContentResponse.class);
        when(mockResponse.text()).thenReturn("INVALID_CATEGORY");

        when(mockModels.generateContent(anyString(), anyString(), any())).thenReturn(mockResponse);

        assertThrows(PdfProcessingException.class, () -> service.classify("Some text"));
    }
}
