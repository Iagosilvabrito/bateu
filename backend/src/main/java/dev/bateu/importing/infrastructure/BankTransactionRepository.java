package dev.bateu.importing.infrastructure;

import dev.bateu.importing.domain.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {

    @Modifying
    @Query(value = """
            INSERT INTO bank_transaction
                (company_id, external_id, transaction_date, amount, description, payer_name)
            VALUES
                (:companyId, :externalId, :transactionDate, :amount, :description, :payerName)
            ON CONFLICT (company_id, external_id) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(@Param("companyId") Long companyId,
                       @Param("externalId") String externalId,
                       @Param("transactionDate") LocalDate transactionDate,
                       @Param("amount") BigDecimal amount,
                       @Param("description") String description,
                       @Param("payerName") String payerName);

    @Query(value = """
            SELECT t.* FROM bank_transaction t
            WHERE t.company_id = :companyId
              AND t.amount > 0
              AND NOT EXISTS (SELECT 1 FROM reconciliation r WHERE r.bank_transaction_id = t.id)
            ORDER BY t.transaction_date, t.id
            """, nativeQuery = true)
    List<BankTransaction> findUnreconciledIncoming(@Param("companyId") Long companyId);
}
