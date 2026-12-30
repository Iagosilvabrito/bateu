package dev.bateu.reconciliation.application;

import dev.bateu.TestcontainersConfiguration;
import dev.bateu.company.CompanyNotFoundException;
import dev.bateu.importing.domain.BankTransaction;
import dev.bateu.importing.infrastructure.BankTransactionRepository;
import dev.bateu.invoicing.domain.Invoice;
import dev.bateu.invoicing.domain.InvoiceStatus;
import dev.bateu.invoicing.infrastructure.InvoiceRepository;
import dev.bateu.reconciliation.domain.Reconciliation;
import dev.bateu.reconciliation.infrastructure.ReconciliationRepository;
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
import static org.junit.jupiter.api.Assertions.assertThrows;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class ReconciliationServiceTest {

    @Autowired
    private ReconciliationService service;

    @Autowired
    private BankTransactionRepository transactionRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private ReconciliationRepository reconciliationRepository;

    @Autowired
    private JdbcTemplate jdbc;

    private Long companyId;

    @BeforeEach
    void createCompany() {
        companyId = createCompany("Academia Fictícia Ltda");
    }

    @Test
    void shouldMarkTheInvoiceAsPaidAndRecordWhy() {
        Invoice maria = invoice(companyId, "Maria Souza", "150.00", LocalDate.of(2026, 12, 5));
        BankTransaction pix = pix(companyId, "E0001", "Maria Souza", "150.00", LocalDate.of(2026, 12, 3));

        ReconciliationResult result = service.reconcile(companyId);

        assertEquals(new ReconciliationResult(1, 0), result);
        assertEquals(InvoiceStatus.PAID, invoiceRepository.findById(maria.getId()).orElseThrow().getStatus());
        List<Reconciliation> reconciliations = reconciliationRepository.findAll();
        assertEquals(1, reconciliations.size());
        assertEquals(pix.getId(), reconciliations.getFirst().getBankTransactionId());
        assertEquals(maria.getId(), reconciliations.getFirst().getInvoiceId());
    }

    @Test
    void shouldLeaveThePixUnmatchedWhenNoRuleApplies() {
        invoice(companyId, "Maria Souza", "150.00", LocalDate.of(2026, 12, 5));
        pix(companyId, "E0001", "Maria Sousa", "150.00", LocalDate.of(2026, 12, 3));

        ReconciliationResult result = service.reconcile(companyId);

        assertEquals(new ReconciliationResult(0, 1), result);
        assertEquals(0, reconciliationRepository.count());
    }

    @Test
    void shouldPayEachInvoiceOnlyOnce() {
        invoice(companyId, "Maria Souza", "150.00", LocalDate.of(2026, 12, 5));
        pix(companyId, "E0001", "Maria Souza", "150.00", LocalDate.of(2026, 12, 3));
        pix(companyId, "E0002", "Maria Souza", "150.00", LocalDate.of(2026, 12, 4));

        ReconciliationResult result = service.reconcile(companyId);

        assertEquals(new ReconciliationResult(1, 1), result);
    }

    @Test
    void shouldNotReconcileAgainWhenRunTwice() {
        invoice(companyId, "Maria Souza", "150.00", LocalDate.of(2026, 12, 5));
        pix(companyId, "E0001", "Maria Souza", "150.00", LocalDate.of(2026, 12, 3));
        service.reconcile(companyId);

        ReconciliationResult second = service.reconcile(companyId);

        assertEquals(new ReconciliationResult(0, 0), second);
        assertEquals(1, reconciliationRepository.count());
    }

    @Test
    void shouldIgnoreOutgoingPix() {
        pix(companyId, "E0003", null, "-80.00", LocalDate.of(2026, 12, 3));

        assertEquals(new ReconciliationResult(0, 0), service.reconcile(companyId));
    }

    @Test
    void shouldNotUseInvoicesFromAnotherCompany() {
        Long otherCompanyId = createCompany("Escola Fictícia Ltda");
        invoice(otherCompanyId, "Maria Souza", "150.00", LocalDate.of(2026, 12, 5));
        pix(companyId, "E0001", "Maria Souza", "150.00", LocalDate.of(2026, 12, 3));

        assertEquals(new ReconciliationResult(0, 1), service.reconcile(companyId));
    }

    @Test
    void shouldFailWhenTheCompanyDoesNotExist() {
        assertThrows(CompanyNotFoundException.class, () -> service.reconcile(999_999L));
    }

    private Invoice invoice(Long companyId, String customerName, String amount, LocalDate dueDate) {
        return invoiceRepository.save(Invoice.builder()
                .companyId(companyId)
                .customerName(customerName)
                .amount(new BigDecimal(amount))
                .dueDate(dueDate)
                .build());
    }

    private BankTransaction pix(Long companyId, String externalId, String payerName, String amount, LocalDate date) {
        return transactionRepository.save(BankTransaction.builder()
                .companyId(companyId)
                .externalId(externalId)
                .transactionDate(date)
                .amount(new BigDecimal(amount))
                .description(amount.startsWith("-") ? "PIX ENVIADO" : "PIX RECEBIDO")
                .payerName(payerName)
                .build());
    }

    private Long createCompany(String name) {
        return jdbc.queryForObject(
                "INSERT INTO company (name) VALUES (?) RETURNING id", Long.class, name);
    }
}
