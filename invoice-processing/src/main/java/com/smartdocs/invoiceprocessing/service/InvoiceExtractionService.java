
package com.smartdocs.invoiceprocessing.service;

import com.smartdocs.invoiceprocessing.dto.InvoiceExtractionResponse;
import com.smartdocs.invoiceprocessing.exception.FileProcessingException;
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

    public InvoiceExtractionResponse extractInvoice(MultipartFile file) {

        try {
            String rawText = documentTextExtractor.extractText(file);

            System.out.println("\n========== EXTRACTED INVOICE TEXT ==========");
            System.out.println(rawText);
            System.out.println("============================================\n");

            if (rawText == null || rawText.isBlank()) {
                throw new FileProcessingException(
                        "No text could be extracted from the uploaded invoice."
                );
            }

            InvoiceExtractionResponse response =
                    invoiceDataExtractor.extractInvoiceData(rawText);

            if (response == null) {
                throw new FileProcessingException(
                        "Invoice data extraction returned an empty response."
                );
            }

            System.out.println("========== PARSED INVOICE DATA ==========");
            System.out.println("Vendor       : " + response.vendorName());
            System.out.println("Invoice No   : " + response.invoiceNumber());
            System.out.println("Invoice Date : " + response.invoiceDate());
            System.out.println("Due Date     : " + response.dueDate());
            System.out.println("Subtotal     : " + response.subtotal());
            System.out.println("Tax          : " + response.tax());
            System.out.println("Total        : " + response.total());
            System.out.println("Currency     : " + response.currency());
            System.out.println("Warnings     : " + response.warnings());
            System.out.println("=========================================\n");

            return response;

        } catch (IOException | TesseractException e) {
            throw new FileProcessingException(
                    "Unable to extract invoice text: " + e.getMessage()
            );

        } catch (FileProcessingException e) {
            throw e;

        } catch (Exception e) {
            throw new FileProcessingException(
                    "Invoice extraction failed: " + e.getMessage()
            );
        }
    }
}
