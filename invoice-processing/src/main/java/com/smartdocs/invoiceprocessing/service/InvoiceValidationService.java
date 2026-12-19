package com.smartdocs.invoiceprocessing.service;

import com.smartdocs.invoiceprocessing.entity.Invoice;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceValidationService {

    public List<String> validateInvoice(Invoice invoice) {

        List<String> errors = new ArrayList<>();

        validateRequiredFields(invoice, errors);
        validateDates(invoice, errors);
        validateMonetaryAmounts(invoice, errors);

        if (!errors.isEmpty()) {

            invoice.setReviewStatus("HUMAN_REVIEW");
            invoice.setReviewReason(String.join("; ", errors));

        } else {

            invoice.setReviewStatus("PROCESSED");
            invoice.setReviewReason(
                    "Invoice extracted and validated successfully"
            );
        }

        return errors;
    }

    private void validateRequiredFields(
            Invoice invoice,
            List<String> errors) {

        if (invoice.getVendor() == null ||
                invoice.getVendor().getId() == null) {

            errors.add("Vendor information is missing");
        }

        if (invoice.getInvoiceNumber() == null ||
                invoice.getInvoiceNumber().isBlank()) {

            errors.add("Invoice number is missing");
        }

        if (invoice.getInvoiceDate() == null) {

            errors.add("Invoice date is missing");
        }

        if (invoice.getSubtotal() == null) {

            errors.add("Subtotal is missing");
        }

        if (invoice.getTax() == null) {

            errors.add("Tax amount is missing");
        }

        if (invoice.getTotal() == null) {

            errors.add("Total amount is missing");
        }
    }

    private void validateDates(
            Invoice invoice,
            List<String> errors) {

        LocalDate invoiceDate = invoice.getInvoiceDate();
        LocalDate dueDate = invoice.getDueDate();

        if (invoiceDate == null) {
            return;
        }

        if (invoiceDate.isAfter(LocalDate.now())) {

            errors.add("Invoice date cannot be in the future");
        }

        if (dueDate != null && dueDate.isBefore(invoiceDate)) {

            errors.add("Due date cannot be before invoice date");
        }
    }

    private void validateMonetaryAmounts(
            Invoice invoice,
            List<String> errors) {

        BigDecimal subtotal = invoice.getSubtotal();
        BigDecimal tax = invoice.getTax();
        BigDecimal total = invoice.getTotal();

        if (subtotal != null && subtotal.signum() < 0) {

            errors.add("Subtotal cannot be negative");
        }

        if (tax != null && tax.signum() < 0) {

            errors.add("Tax cannot be negative");
        }

        if (total != null && total.signum() < 0) {

            errors.add("Total cannot be negative");
        }

        if (subtotal != null &&
                tax != null &&
                total != null &&
                subtotal.signum() >= 0 &&
                tax.signum() >= 0 &&
                total.signum() >= 0) {

            BigDecimal expectedTotal = subtotal.add(tax);

            if (expectedTotal.compareTo(total) != 0) {

                errors.add(
                        "Total does not match subtotal + tax"
                );
            }
        }
    }
}