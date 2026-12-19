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

        String text = rawText.replace('\u00A0', ' ');

        // 1. Extract vendor name
        String vendorName = extractVendorName(text);

        if (vendorName == null) {
            warnings.add("Vendor name could not be identified reliably.");
        }

        // 2. Extract invoice number
        String invoiceNumber = extractInvoiceNumber(text);

        if (invoiceNumber == null) {
            warnings.add("Invoice number could not be extracted.");
        }

        // 3. Extract dates
        LocalDate invoiceDate = extractDate(text, "Invoice\\s*Date");
        LocalDate dueDate = extractDate(text, "Due\\s*Date");

        if (invoiceDate == null) {
            warnings.add("Invoice date could not be extracted.");
        }

        // 4. Extract monetary amounts
        BigDecimal subtotal = extractAmount(text, "Subtotal");
        BigDecimal tax = extractAmount(text, "Tax(?:\\s*\\([^\\r\\n]*\\))?");
        BigDecimal total = extractAmount(text, "Total");

        if (subtotal == null) {
            warnings.add("Subtotal amount could not be extracted.");
        }

        if (tax == null) {
            warnings.add("Tax amount could not be extracted.");
        }

        if (total == null) {
            warnings.add("Total amount could not be extracted.");
        }

        // 5. Identify currency
        String currency = null;

        String upperText = text.toUpperCase(Locale.ROOT);

        if (text.contains("₹") || upperText.contains("INR")) {
            currency = "INR";
        } else if (text.contains("$") || upperText.contains("USD")) {
            currency = "USD";
        } else if (text.contains("€") || upperText.contains("EUR")) {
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

    // Extract vendor name
    private String extractVendorName(String text) {

        String vendor = extractValue(
                text,
                "(?im)^\\s*(?:Vendor(?:\\s*Name)?|Supplier(?:\\s*Name)?)\\s*[:\\-]\\s*(.+)$"
        );

        if (vendor != null && !vendor.isBlank()) {
            return vendor.trim();
        }

        // Fallback: find the first meaningful company-like line
        for (String line : text.split("\\R")) {

            String candidate = line.trim();

            if (candidate.isEmpty()) {
                continue;
            }

            String upper = candidate.toUpperCase(Locale.ROOT);

            if (upper.equals("INVOICE") ||
                    upper.equals("TAX INVOICE") ||
                    upper.startsWith("INVOICE NUMBER") ||
                    upper.startsWith("INVOICE NO") ||
                    upper.startsWith("INVOICE DATE") ||
                    upper.startsWith("DUE DATE") ||
                    upper.startsWith("CURRENCY") ||
                    upper.startsWith("DESCRIPTION") ||
                    upper.startsWith("SUBTOTAL") ||
                    upper.startsWith("TAX") ||
                    upper.startsWith("TOTAL") ||
                    upper.startsWith("PAYMENT")) {

                continue;
            }

            return candidate;
        }

        return null;
    }

    // Extract a labeled value from a line
    private String extractValue(String text, String regex) {

        Matcher matcher = Pattern.compile(regex).matcher(text);

        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return null;
    }

    // Extract invoice number
    private String extractInvoiceNumber(String text) {

        Pattern pattern = Pattern.compile(
                "(?i)Invoice\\s*(?:Number|No\\.?|#)\\s*[:\\-]?\\s*([A-Z0-9][A-Z0-9/._-]*)"
        );

        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return null;
    }

    // Extract invoice dates
    private LocalDate extractDate(String text, String label) {

        String value = extractValue(
                text,
                "(?im)^\\s*" + label + "\\s*[:\\-]\\s*(.+)$"
        );

        if (value == null) {
            return null;
        }

        value = value.trim();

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
                // Try the next date format
            }
        }

        return null;
    }

    // Extract monetary amounts, including values on the next line
    private BigDecimal extractAmount(String text, String label) {

        String[] lines = text.split("\\R");

        Pattern labelPattern = Pattern.compile(
                "^\\s*" + label + "\\s*[:\\-]?\\s*(.*)$",
                Pattern.CASE_INSENSITIVE
        );

        Pattern amountPattern = Pattern.compile(
                "(?:INR|USD|EUR|Rs\\.?|₹|\\$|€)?\\s*(-?\\d[\\d,]*(?:\\.\\d{1,2})?)",
                Pattern.CASE_INSENSITIVE
        );

        for (int i = 0; i < lines.length; i++) {

            Matcher labelMatcher = labelPattern.matcher(lines[i]);

            if (!labelMatcher.find()) {
                continue;
            }

            // First check whether the amount is on the same line
            String value = labelMatcher.group(1);

            Matcher amountMatcher = amountPattern.matcher(value);

            if (amountMatcher.find()) {
                return parseAmount(amountMatcher.group(1));
            }

            // Otherwise look for the amount on the next non-empty line
            for (int j = i + 1; j < lines.length; j++) {

                String nextLine = lines[j].trim();

                if (nextLine.isEmpty()) {
                    continue;
                }

                Matcher nextAmountMatcher =
                        amountPattern.matcher(nextLine);

                if (nextAmountMatcher.find()) {
                    return parseAmount(nextAmountMatcher.group(1));
                }

                break;
            }
        }

        return null;
    }

    private BigDecimal parseAmount(String value) {

        try {
            return new BigDecimal(value.replace(",", ""));
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}