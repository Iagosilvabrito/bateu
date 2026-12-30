package dev.bateu.reconciliation.domain;

import dev.bateu.importing.domain.BankTransaction;
import dev.bateu.invoicing.domain.Invoice;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ExactMatchRule {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final int daysBefore;
    private final int daysAfter;

    public ExactMatchRule(int daysBefore, int daysAfter) {
        this.daysBefore = daysBefore;
        this.daysAfter = daysAfter;
    }

    public Optional<Match> findMatch(BankTransaction transaction, List<Invoice> openInvoices) {
        if (transaction.getAmount().signum() <= 0) {
            return Optional.empty();
        }

        String payerName = normalize(transaction.getPayerName());
        if (payerName == null) {
            return Optional.empty();
        }

        List<Invoice> candidates = new ArrayList<>();
        for (Invoice invoice : openInvoices) {
            boolean sameAmount = invoice.getAmount().compareTo(transaction.getAmount()) == 0;
            boolean sameName = payerName.equals(normalize(invoice.getCustomerName()));
            boolean withinWindow = isWithinWindow(transaction.getTransactionDate(), invoice.getDueDate());
            if (sameAmount && sameName && withinWindow) {
                candidates.add(invoice);
            }
        }

        if (candidates.isEmpty()) {
            return Optional.empty();
        }

        Invoice oldest = candidates.getFirst();
        for (Invoice candidate : candidates) {
            if (isOlder(candidate, oldest)) {
                oldest = candidate;
            }
        }

        return Optional.of(new Match(oldest, explain(transaction, oldest, candidates.size())));
    }

    private boolean isWithinWindow(LocalDate paymentDate, LocalDate dueDate) {
        LocalDate earliest = dueDate.minusDays(daysBefore);
        LocalDate latest = dueDate.plusDays(daysAfter);
        return !paymentDate.isBefore(earliest) && !paymentDate.isAfter(latest);
    }

    private boolean isOlder(Invoice candidate, Invoice current) {
        if (!candidate.getDueDate().equals(current.getDueDate())) {
            return candidate.getDueDate().isBefore(current.getDueDate());
        }
        return candidate.getId() < current.getId();
    }

    private String explain(BankTransaction transaction, Invoice invoice, int candidates) {
        String base = "Valor, nome e data batem: Pix de " + transaction.getTransactionDate().format(DATE_FORMAT)
                + " para a fatura de " + invoice.getCustomerName()
                + " que vence em " + invoice.getDueDate().format(DATE_FORMAT) + ".";
        if (candidates == 1) {
            return base;
        }
        return base + " Havia " + candidates + " faturas iguais em aberto; foi paga a de vencimento mais antigo.";
    }

    static String normalize(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String withoutAccents = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return withoutAccents.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
