
package com.smartdocs.invoiceprocessing.service;

import com.smartdocs.invoiceprocessing.entity.Invoice;
import com.smartdocs.invoiceprocessing.repository.InvoiceRepository;

import org.springframework.stereotype.Service;

@Service
public class DuplicateDetectionService {

    private final InvoiceRepository invoiceRepository;

    public DuplicateDetectionService(
            InvoiceRepository invoiceRepository) {

        this.invoiceRepository = invoiceRepository;
    }

    public boolean checkAndFlagDuplicate(Invoice invoice) {

        // Validate vendor
        if (invoice.getVendor() == null ||
                invoice.getVendor().getId() == null) {

            throw new IllegalArgumentException(
                    "Vendor information is required"
            );
        }

        // Get vendor ID
        Long vendorId = invoice.getVendor().getId();

        // Get normalized invoice number
        String invoiceNumber =
                invoice.getNormalizedInvoiceNumber();

        if (invoiceNumber == null || invoiceNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "Normalized invoice number is required"
            );
        }

        // Check duplicate
        boolean duplicate = invoiceRepository
                .existsByVendor_IdAndNormalizedInvoiceNumber(
                        vendorId,
                        invoiceNumber
                );

        // Flag for human review
        if (duplicate) {

            invoice.setReviewStatus("HUMAN_REVIEW");

            invoice.setReviewReason(
                    "Possible duplicate: same vendor and invoice number"
            );
        }

        return duplicate;
    }
}

