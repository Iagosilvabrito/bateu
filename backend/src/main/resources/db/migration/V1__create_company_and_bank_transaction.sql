CREATE TABLE company(
    id BIGSERIAL  PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE bank_transaction(
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES company(id),
    external_id VARCHAR(100)	NOT NULL,
    transaction_date DATE NOT NULL,
    amount NUMERIC(15,2) NOT NULL,
    description VARCHAR(500) NOT NULL,
    payer_name VARCHAR(200),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_bank_transaction_company_external_id UNIQUE (company_id, external_id)
);