
package com.smartdocs.invoiceprocessing.repository;

import com.smartdocs.invoiceprocessing.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    boolean existsByVendor_IdAndNormalizedInvoiceNumber(
            Long vendorId,
            String normalizedInvoiceNumber
    );

    List<Invoice> findByVendor_Id(Long vendorId);

    List<Invoice> findByReviewStatus(String reviewStatus);
}

