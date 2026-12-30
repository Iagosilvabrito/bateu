package dev.bateu.reconciliation.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
@Table(name = "reconciliation")
@Entity
public class Reconciliation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "company_id")
    private Long companyId;
    @Column(name = "bank_transaction_id")
    private Long bankTransactionId;
    @Column(name = "invoice_id")
    private Long invoiceId;
    @Enumerated(EnumType.STRING)
    @Column(name = "method")
    private MatchMethod method;
    @Column(name = "explanation")
    private String explanation;
    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;
}
