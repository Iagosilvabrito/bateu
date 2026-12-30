package dev.bateu.reconciliation.application;

import dev.bateu.company.CompanyNotFoundException;
import dev.bateu.company.infrastructure.CompanyRepository;
import dev.bateu.importing.domain.BankTransaction;
import dev.bateu.importing.infrastructure.BankTransactionRepository;
import dev.bateu.invoicing.domain.Invoice;
import dev.bateu.invoicing.domain.InvoiceStatus;
import dev.bateu.invoicing.infrastructure.InvoiceRepository;
import dev.bateu.reconciliation.domain.ExactMatchRule;
import dev.bateu.reconciliation.domain.Match;
import dev.bateu.reconciliation.domain.MatchMethod;
import dev.bateu.reconciliation.domain.Reconciliation;
import dev.bateu.reconciliation.infrastructure.ReconciliationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReconciliationService {

    private final CompanyRepository companyRepository;
    private final BankTransactionRepository bankTransactionRepository;
    private final InvoiceRepository invoiceRepository;
    private final ReconciliationRepository reconciliationRepository;
    private final ReconciliationProperties properties;

    @Transactional
    public ReconciliationResult reconcile(Long companyId) {
        if (!companyRepository.existsById(companyId)) {
            throw new CompanyNotFoundException(companyId);
        }

        List<BankTransaction> pending = bankTransactionRepository.findUnreconciledIncoming(companyId);
        List<Invoice> openInvoices = new ArrayList<>(
                invoiceRepository.findByCompanyIdAndStatus(companyId, InvoiceStatus.OPEN));
        ExactMatchRule rule = new ExactMatchRule(properties.daysBefore(), properties.daysAfter());

        int matched = 0;
        for (BankTransaction transaction : pending) {
            Optional<Match> match = rule.findMatch(transaction, openInvoices);
            if (match.isPresent()) {
                Invoice invoice = match.get().invoice();
                invoice.markAsPaid();
                reconciliationRepository.save(Reconciliation.builder()
                        .companyId(companyId)
                        .bankTransactionId(transaction.getId())
                        .invoiceId(invoice.getId())
                        .method(MatchMethod.EXACT_MATCH)
                        .explanation(match.get().explanation())
                        .build());
                openInvoices.remove(invoice);
                matched++;
            }
        }

        return new ReconciliationResult(matched, pending.size() - matched);
    }
}
