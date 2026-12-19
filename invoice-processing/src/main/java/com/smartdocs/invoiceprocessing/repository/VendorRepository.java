
package com.smartdocs.invoiceprocessing.repository;

import com.smartdocs.invoiceprocessing.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, Long> {

    Optional<Vendor> findByNormalizedName(String normalizedName);

    boolean existsByNormalizedName(String normalizedName);
}
