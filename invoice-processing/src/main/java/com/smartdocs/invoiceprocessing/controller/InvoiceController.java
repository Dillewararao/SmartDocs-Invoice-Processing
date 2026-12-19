package com.smartdocs.invoiceprocessing.controller;

import com.smartdocs.invoiceprocessing.dto.InvoiceExtractionResponse;
import com.smartdocs.invoiceprocessing.entity.Invoice;
import com.smartdocs.invoiceprocessing.entity.Vendor;
import com.smartdocs.invoiceprocessing.repository.VendorRepository;
import com.smartdocs.invoiceprocessing.service.InvoiceExtractionService;
import com.smartdocs.invoiceprocessing.service.InvoiceService;
import com.smartdocs.invoiceprocessing.service.InvoiceValidationService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceExtractionService invoiceExtractionService;
    private final InvoiceValidationService invoiceValidationService;
    private final VendorRepository vendorRepository;

    public InvoiceController(
            InvoiceService invoiceService,
            InvoiceExtractionService invoiceExtractionService,
            InvoiceValidationService invoiceValidationService,
            VendorRepository vendorRepository) {

        this.invoiceService = invoiceService;
        this.invoiceExtractionService = invoiceExtractionService;
        this.invoiceValidationService = invoiceValidationService;
        this.vendorRepository = vendorRepository;
    }

    // 1. Get all invoices
    @GetMapping
    public List<Invoice> getAllInvoices() {

        return invoiceService.getAllInvoices();
    }

    // 2. Get invoice by ID
    @GetMapping("/{id}")
    public Invoice getInvoiceById(@PathVariable Long id) {

        return invoiceService.getInvoiceById(id);
    }

    // 3. Get invoices by vendor ID
    @GetMapping("/vendor/{vendorId}")
    public List<Invoice> getInvoicesByVendor(
            @PathVariable Long vendorId) {

        return invoiceService.getInvoicesByVendor(vendorId);
    }

    // 4. Get invoices requiring human review
    @GetMapping("/review")
    public List<Invoice> getInvoicesForReview() {

        return invoiceService.getInvoicesForReview();
    }

    // 5. Upload invoice
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Invoice> uploadInvoice(
            @RequestParam("file") MultipartFile file) {

        // Check uploaded file
        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please upload an invoice file"
            );
        }

        // Extract invoice details
        InvoiceExtractionResponse extracted =
                invoiceExtractionService.extractInvoice(file);

        // Validate vendor name
        String vendorName = extracted.vendorName();

        if (vendorName == null || vendorName.isBlank()) {

            throw new IllegalArgumentException(
                    "Vendor name could not be extracted from invoice"
            );
        }

        // Normalize vendor name
        String normalizedVendorName =
                vendorName.trim().toLowerCase(Locale.ROOT);

        // Find existing vendor or create a new one
        Vendor vendor = vendorRepository
                .findByNormalizedName(normalizedVendorName)
                .orElseGet(() -> {

                    Vendor newVendor = new Vendor();

                    newVendor.setVendorName(vendorName.trim());
                    newVendor.setNormalizedName(normalizedVendorName);

                    return vendorRepository.save(newVendor);
                });

        // Create invoice entity
        Invoice invoice = new Invoice();

        invoice.setVendor(vendor);
        invoice.setInvoiceNumber(extracted.invoiceNumber());
        invoice.setInvoiceDate(extracted.invoiceDate());
        invoice.setDueDate(extracted.dueDate());
        invoice.setSubtotal(extracted.subtotal());
        invoice.setTax(extracted.tax());
        invoice.setTotal(extracted.total());
        invoice.setCurrency(extracted.currency());

        // Validate invoice
        invoiceValidationService.validateInvoice(invoice);

        // Save invoice
        Invoice savedInvoice = invoiceService.saveInvoice(invoice);

        return ResponseEntity.ok(savedInvoice);
    }
}