package dev.bateu.reconciliation.domain;

import dev.bateu.importing.domain.BankTransaction;
import dev.bateu.invoicing.domain.Invoice;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExactMatchRuleTest {

    private static final LocalDate DUE_DATE = LocalDate.of(2026, 12, 5);

    private final ExactMatchRule rule = new ExactMatchRule(5, 10);

    @Test
    void shouldMatchWhenAmountNameAndDateMatch() {
        Invoice maria = invoice(1L, "Maria Souza", "150.00", DUE_DATE);
        Invoice joao = invoice(2L, "João Lima", "150.00", DUE_DATE);
        Invoice mariaOther = invoice(3L, "Maria Souza", "89.90", LocalDate.of(2026, 12, 10));

        Optional<Match> match = rule.findMatch(pix("Maria Souza", "150.00", LocalDate.of(2026, 12, 3)),
                List.of(maria, joao, mariaOther));

        assertEquals(maria, match.orElseThrow().invoice());
    }

    @Test
    void shouldIgnoreCaseAndAccentsInTheName() {
        Invoice joao = invoice(1L, "João Lima", "150.00", DUE_DATE);

        Optional<Match> match = rule.findMatch(pix("  JOAO   LIMA ", "150.00", DUE_DATE), List.of(joao));

        assertEquals(joao, match.orElseThrow().invoice());
    }

    @Test
    void shouldCompareAmountsIgnoringScale() {
        Invoice maria = invoice(1L, "Maria Souza", "150.00", DUE_DATE);

        Optional<Match> match = rule.findMatch(pix("Maria Souza", "150.0", DUE_DATE), List.of(maria));

        assertEquals(maria, match.orElseThrow().invoice());
    }

    @Test
    void shouldNotMatchWhenTheAmountIsDifferent() {
        Invoice maria = invoice(1L, "Maria Souza", "150.00", DUE_DATE);

        Optional<Match> match = rule.findMatch(pix("Maria Souza", "153.00", DUE_DATE), List.of(maria));

        assertTrue(match.isEmpty());
    }

    @Test
    void shouldNotMatchWhenTheNameIsOnlySimilar() {
        Invoice maria = invoice(1L, "Maria Souza", "150.00", DUE_DATE);

        assertTrue(rule.findMatch(pix("Maria Sousa", "150.00", DUE_DATE), List.of(maria)).isEmpty());
        assertTrue(rule.findMatch(pix("Maria S.", "150.00", DUE_DATE), List.of(maria)).isEmpty());
        assertTrue(rule.findMatch(pix("José Souza", "150.00", DUE_DATE), List.of(maria)).isEmpty());
    }

    @Test
    void shouldNotMatchWhenThePixHasNoPayerName() {
        Invoice maria = invoice(1L, "Maria Souza", "150.00", DUE_DATE);

        assertTrue(rule.findMatch(pix(null, "150.00", DUE_DATE), List.of(maria)).isEmpty());
    }

    @Test
    void shouldAcceptPaymentsFromFiveDaysBeforeToTenDaysAfterTheDueDate() {
        Invoice maria = invoice(1L, "Maria Souza", "150.00", DUE_DATE);

        assertTrue(rule.findMatch(pix("Maria Souza", "150.00", DUE_DATE.minusDays(5)), List.of(maria)).isPresent());
        assertTrue(rule.findMatch(pix("Maria Souza", "150.00", DUE_DATE.plusDays(10)), List.of(maria)).isPresent());
    }

    @Test
    void shouldRejectPaymentsOutsideTheWindow() {
        Invoice maria = invoice(1L, "Maria Souza", "150.00", DUE_DATE);

        assertTrue(rule.findMatch(pix("Maria Souza", "150.00", DUE_DATE.minusDays(6)), List.of(maria)).isEmpty());
        assertTrue(rule.findMatch(pix("Maria Souza", "150.00", DUE_DATE.plusDays(11)), List.of(maria)).isEmpty());
    }

    @Test
    void shouldPayTheOldestInvoiceWhenTheSamePersonHasTwoEqualInvoices() {
        Invoice december = invoice(1L, "Maria Souza", "150.00", LocalDate.of(2026, 12, 5));
        Invoice november = invoice(2L, "Maria Souza", "150.00", LocalDate.of(2026, 11, 28));

        Match match = rule.findMatch(pix("Maria Souza", "150.00", LocalDate.of(2026, 12, 3)),
                List.of(december, november)).orElseThrow();

        assertEquals(november, match.invoice());
        assertTrue(match.explanation().contains("Havia 2 faturas iguais"));
    }

    @Test
    void shouldIgnoreOutgoingPix() {
        Invoice maria = invoice(1L, "Maria Souza", "150.00", DUE_DATE);

        assertTrue(rule.findMatch(pix("Maria Souza", "-150.00", DUE_DATE), List.of(maria)).isEmpty());
    }

    @Test
    void shouldExplainTheMatch() {
        Invoice maria = invoice(1L, "Maria Souza", "150.00", DUE_DATE);

        Match match = rule.findMatch(pix("Maria Souza", "150.00", LocalDate.of(2026, 12, 3)), List.of(maria))
                .orElseThrow();

        assertEquals("Valor, nome e data batem: Pix de 03/12/2026 para a fatura de Maria Souza "
                + "que vence em 05/12/2026.", match.explanation());
    }

    private BankTransaction pix(String payerName, String amount, LocalDate date) {
        return BankTransaction.builder()
                .id(100L)
                .externalId("E0001")
                .transactionDate(date)
                .amount(new BigDecimal(amount))
                .description("PIX RECEBIDO")
                .payerName(payerName)
                .build();
    }

    private Invoice invoice(Long id, String customerName, String amount, LocalDate dueDate) {
        return Invoice.builder()
                .id(id)
                .customerName(customerName)
                .amount(new BigDecimal(amount))
                .dueDate(dueDate)
                .build();
    }
}
