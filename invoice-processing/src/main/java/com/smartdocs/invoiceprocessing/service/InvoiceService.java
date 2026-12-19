package com.smartdocs.invoiceprocessing.service;

import com.smartdocs.invoiceprocessing.entity.Invoice;
import com.smartdocs.invoiceprocessing.entity.Vendor;
import com.smartdocs.invoiceprocessing.repository.InvoiceRepository;
import com.smartdocs.invoiceprocessing.repository.VendorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final VendorRepository vendorRepository;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            VendorRepository vendorRepository) {

        this.invoiceRepository = invoiceRepository;
        this.vendorRepository = vendorRepository;
    }

    @Transactional
    public Invoice saveInvoice(Invoice invoice) {

        // Check vendor
        if (invoice.getVendor() == null ||
                invoice.getVendor().getId() == null) {

            throw new IllegalArgumentException(
                    "Vendor information is required"
            );
        }

        Long vendorId = invoice.getVendor().getId();

        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Vendor not found"));

        // Check invoice number
        if (invoice.getInvoiceNumber() == null ||
                invoice.getInvoiceNumber().isBlank()) {

            throw new IllegalArgumentException(
                    "Invoice number is required"
            );
        }

        // Normalize invoice number
        String normalizedNumber =
                invoice.getInvoiceNumber().trim()
                        .toUpperCase(Locale.ROOT);

        invoice.setNormalizedInvoiceNumber(normalizedNumber);
        invoice.setVendor(vendor);

        // Check duplicate invoice
        boolean duplicate = invoiceRepository
                .existsByVendor_IdAndNormalizedInvoiceNumber(
                        vendorId,
                        normalizedNumber
                );

        // Duplicate invoices always require human review
        if (duplicate) {

            invoice.setReviewStatus("HUMAN_REVIEW");

            invoice.setReviewReason(
                    "Possible duplicate: same vendor and invoice number"
            );
        }

        // Preserve the validation status for non-duplicates
        return invoiceRepository.save(invoice);
    }

    @Transactional(readOnly = true)
    public Invoice getInvoiceById(Long id) {

        return invoiceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invoice not found with ID: " + id
                        ));
    }

    @Transactional(readOnly = true)
    public List<Invoice> getAllInvoices() {

        return invoiceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Invoice> getInvoicesByVendor(Long vendorId) {

        return invoiceRepository.findByVendor_Id(vendorId);
    }

    @Transactional(readOnly = true)
    public List<Invoice> getInvoicesForReview() {

        return invoiceRepository.findByReviewStatus("HUMAN_REVIEW");
    }
}