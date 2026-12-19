
package com.smartdocs.invoiceprocessing.service;

import com.smartdocs.invoiceprocessing.dto.InvoiceExtractionResponse;
import com.smartdocs.invoiceprocessing.processor.DocumentTextExtractor;
import com.smartdocs.invoiceprocessing.processor.InvoiceDataExtractor;

import net.sourceforge.tess4j.TesseractException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class InvoiceExtractionService {

    private final DocumentTextExtractor documentTextExtractor;
    private final InvoiceDataExtractor invoiceDataExtractor;

    public InvoiceExtractionService(
            DocumentTextExtractor documentTextExtractor,
            InvoiceDataExtractor invoiceDataExtractor) {

        this.documentTextExtractor = documentTextExtractor;
        this.invoiceDataExtractor = invoiceDataExtractor;
    }

    public InvoiceExtractionResponse extractInvoice(
            MultipartFile file) {

        try {

            // Step 1: Extract raw text from PDF or image
            String rawText =
                    documentTextExtractor.extractText(file);

            // Step 2: Check extracted text
            if (rawText == null || rawText.isBlank()) {

                throw new IllegalArgumentException(
                        "No readable text found in invoice"
                );
            }

            // Step 3: Convert raw text into structured data
            InvoiceExtractionResponse response =
                    invoiceDataExtractor.extractInvoiceData(rawText);

            // Step 4: Check extraction result
            if (response == null) {

                throw new IllegalStateException(
                        "Invoice data extraction failed"
                );
            }

            return response;

        } catch (IOException | TesseractException exception) {

            throw new IllegalStateException(
                    "Unable to read invoice document",
                    exception
            );
        }
    }
}

