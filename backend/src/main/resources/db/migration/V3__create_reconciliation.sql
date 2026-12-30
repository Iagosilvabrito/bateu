CREATE TABLE reconciliation(
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES company(id),
    bank_transaction_id BIGINT NOT NULL REFERENCES bank_transaction(id),
    invoice_id BIGINT NOT NULL REFERENCES invoice(id),
    method VARCHAR(30) NOT NULL CHECK (method IN ('EXACT_MATCH')),
    explanation VARCHAR(500) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_reconciliation_bank_transaction UNIQUE (bank_transaction_id),
    CONSTRAINT uk_reconciliation_invoice UNIQUE (invoice_id)
);
