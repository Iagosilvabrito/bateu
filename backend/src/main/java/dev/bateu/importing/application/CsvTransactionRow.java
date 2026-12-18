package dev.bateu.importing.application;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CsvTransactionRow(
        String externalId,
        LocalDate transactionDate,
        BigDecimal amount,
        String description,
        String payerName) {
}
