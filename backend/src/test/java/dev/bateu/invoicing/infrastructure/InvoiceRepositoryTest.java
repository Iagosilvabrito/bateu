package dev.bateu.invoicing.infrastructure;

import dev.bateu.TestcontainersConfiguration;
import dev.bateu.invoicing.domain.Invoice;
import dev.bateu.invoicing.domain.InvoiceStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class InvoiceRepositoryTest {

    @Autowired
    private InvoiceRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    private Long companyId;
    private Long otherCompanyId;

    @BeforeEach
    void createCompanies() {
        companyId = createCompany("Academia Fictícia Ltda");
        otherCompanyId = createCompany("Escola Fictícia Ltda");
    }

    @Test
    void shouldSaveANewInvoiceAsOpen() {
        Invoice saved = repository.save(invoice(companyId, "Maria Souza", "150.00"));

        Invoice found = repository.findById(saved.getId()).orElseThrow();
        assertEquals(InvoiceStatus.OPEN, found.getStatus());
        assertEquals(new BigDecimal("150.00"), found.getAmount());
    }

    @Test
    void shouldFindOnlyTheOpenInvoicesOfTheCompany() {
        repository.save(invoice(companyId, "Maria Souza", "150.00"));
        repository.save(invoice(companyId, "João Lima", "150.00"));
        repository.save(invoice(otherCompanyId, "Ana Costa", "99.90"));
        repository.save(Invoice.builder()
                .companyId(companyId)
                .customerName("Pedro Alves")
                .amount(new BigDecimal("50.00"))
                .dueDate(LocalDate.of(2026, 12, 5))
                .status(InvoiceStatus.PAID)
                .build());

        List<Invoice> open = repository.findByCompanyIdAndStatus(companyId, InvoiceStatus.OPEN);

        assertEquals(2, open.size());
    }

    private Invoice invoice(Long companyId, String customerName, String amount) {
        return Invoice.builder()
                .companyId(companyId)
                .customerName(customerName)
                .amount(new BigDecimal(amount))
                .dueDate(LocalDate.of(2026, 12, 5))
                .build();
    }

    private Long createCompany(String name) {
        return jdbc.queryForObject(
                "INSERT INTO company (name) VALUES (?) RETURNING id", Long.class, name);
    }
}
