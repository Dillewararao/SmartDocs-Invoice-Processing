
package com.smartdocs.invoiceprocessing.processor;

import com.smartdocs.invoiceprocessing.dto.InvoiceExtractionResponse;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class BasicInvoiceDataExtractor implements InvoiceDataExtractor {

    @Override
    public InvoiceExtractionResponse extractInvoiceData(String rawText) {

        List<String> warnings = new ArrayList<>();

        // Extract vendor name
        String vendorName = extractValue(
                rawText,
                "(?im)^Vendor\\s*Name\\s*[:\\-]\\s*(.+)$"
        );

        if (vendorName == null) {
            vendorName = rawText.lines()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .findFirst()
                    .orElse(null);

            warnings.add("Vendor name could not be identified reliably.");
        }

        // Extract invoice number
        String invoiceNumber = extractInvoiceNumber(rawText);

        if (invoiceNumber == null) {
            warnings.add("Invoice number could not be extracted.");
        }

        // Extract dates
        LocalDate invoiceDate = extractDate(rawText, "Invoice\\s*Date");
        LocalDate dueDate = extractDate(rawText, "Due\\s*Date");

        // Extract amounts
        BigDecimal subtotal = extractAmount(rawText, "Subtotal");
        BigDecimal tax = extractAmount(rawText, "Tax");
        BigDecimal total = extractAmount(rawText, "Total");

        if (total == null) {
            warnings.add("Total amount could not be extracted.");
        }

        // Identify currency
        String currency = null;

        if (rawText.contains("₹") ||
                rawText.toUpperCase(Locale.ROOT).contains("INR")) {
            currency = "INR";
        } else if (rawText.contains("$") ||
                rawText.toUpperCase(Locale.ROOT).contains("USD")) {
            currency = "USD";
        } else if (rawText.contains("€") ||
                rawText.toUpperCase(Locale.ROOT).contains("EUR")) {
            currency = "EUR";
        }

        return new InvoiceExtractionResponse(
                vendorName,
                invoiceNumber,
                invoiceDate,
                dueDate,
                subtotal,
                tax,
                total,
                currency,
                List.of(),
                warnings
        );
    }

    private String extractValue(String text, String regex) {

        Matcher matcher = Pattern.compile(regex).matcher(text);

        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return null;
    }

    // Improved invoice number extraction
    private String extractInvoiceNumber(String rawText) {

        String text = rawText.replace('\u00A0', ' ');

        Pattern pattern = Pattern.compile(
                "(?i)Invoice\\s*(?:Number|No\\.?|#)\\s*[:\\-]?\\s*([A-Z0-9][A-Z0-9/._-]*)"
        );

        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return null;
    }

    private LocalDate extractDate(String text, String label) {

        String value = extractValue(
                text,
                "(?im)^" + label + "\\s*[:\\-]\\s*(.+)$"
        );

        if (value == null) {
            return null;
        }

        String[] formats = {
                "yyyy-MM-dd",
                "dd-MM-yyyy",
                "d-M-yyyy",
                "dd/MM/yyyy",
                "d/M/yyyy"
        };

        for (String format : formats) {
            try {
                return LocalDate.parse(
                        value,
                        DateTimeFormatter.ofPattern(format)
                );
            } catch (DateTimeParseException ignored) {
                // Try the next date format.
            }
        }

        return null;
    }

    private BigDecimal extractAmount(String text, String label) {

        String value = extractValue(
                text,
                "(?im)^" + label +
                        "\\s*[:\\-]\\s*[^\\d\\-]*([\\d,]+(?:\\.\\d{1,2})?)"
        );

        if (value == null) {
            return null;
        }

        try {
            return new BigDecimal(value.replace(",", ""));
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
