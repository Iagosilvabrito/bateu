package dev.bateu.reconciliation.domain;

import dev.bateu.invoicing.domain.Invoice;

public record Match(Invoice invoice, String explanation) {
}
