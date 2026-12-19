
package com.smartdocs.invoiceprocessing.processor;

import com.smartdocs.invoiceprocessing.dto.InvoiceExtractionResponse;

public interface InvoiceDataExtractor {

    InvoiceExtractionResponse extractInvoiceData(String rawText);
}
