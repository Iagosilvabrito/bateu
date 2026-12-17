package dev.bateu.importing.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
@Table(name = "bank_transaction")
@Entity
public class BankTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "company_id")
    private Long  companyId;
    @Column(name = "external_id")
    private String externalId;
    @Column(name = "transaction_date")
    private LocalDate transactionDate;
    @Column(name = "amount")
    private BigDecimal amount;
    @Column(name = "description")
    private String description;
    @Column(name = "payer_name")
    private String payerName;
    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

}