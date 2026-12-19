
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

        if (invoice.getVendor() == null ||
                invoice.getVendor().getId() == null) {
            throw new IllegalArgumentException(
                    "Vendor information is required");
        }

        Long vendorId = invoice.getVendor().getId();

        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Vendor not found"));

        if (invoice.getInvoiceNumber() == null ||
                invoice.getInvoiceNumber().isBlank()) {
            throw new IllegalArgumentException(
                    "Invoice number is required");
        }

        String normalizedNumber =
                invoice.getInvoiceNumber().trim()
                        .toUpperCase(Locale.ROOT);

        invoice.setNormalizedInvoiceNumber(normalizedNumber);
        invoice.setVendor(vendor);

        boolean duplicate = invoiceRepository
                .existsByVendor_IdAndNormalizedInvoiceNumber(
                        vendorId, normalizedNumber);

        invoice.setReviewStatus("HUMAN_REVIEW");

        if (duplicate) {
            invoice.setReviewReason(
                    "Possible duplicate: same vendor and invoice number");
        } else {
            invoice.setReviewReason(
                    "Awaiting invoice extraction and validation");
        }

        return invoiceRepository.save(invoice);
    }

    @Transactional(readOnly = true)
    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invoice not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Invoice> getInvoicesByVendor(Long vendorId) {

        if (!vendorRepository.existsById(vendorId)) {
            throw new IllegalArgumentException("Vendor not found: " + vendorId);
        }

        return invoiceRepository.findByVendor_Id(vendorId);
    }

    @Transactional(readOnly = true)
    public List<Invoice> getInvoicesForReview() {
        return invoiceRepository.findByReviewStatus("HUMAN_REVIEW");
    }
}

