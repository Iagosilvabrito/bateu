package dev.bateu.invoicing.infrastructure;

import dev.bateu.invoicing.domain.Invoice;
import dev.bateu.invoicing.domain.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByCompanyIdAndStatus(Long companyId, InvoiceStatus status);
}
