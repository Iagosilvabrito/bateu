package dev.bateu.importing.infrastructure;

import dev.bateu.importing.domain.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {

    /**
     * Grava a transação se ela ainda não existir para a empresa.
     * Quem decide se é duplicada é a constraint UNIQUE (company_id, external_id) da V1:
     * com ON CONFLICT DO NOTHING o Postgres ignora a linha repetida sem dar erro.
     *
     * @return 1 se gravou, 0 se já existia
     */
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
}
