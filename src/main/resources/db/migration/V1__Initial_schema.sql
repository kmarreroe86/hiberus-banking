CREATE TABLE payment_orders (
    id VARCHAR(34) PRIMARY KEY,
    external_reference VARCHAR(64) NOT NULL,
    debtor_iban VARCHAR(34) NOT NULL,
    creditor_iban VARCHAR(34) NOT NULL,
    amount DECIMAL(20, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    remittance_info VARCHAR(140),
    requested_execution_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    last_updated_at TIMESTAMP WITH TIME ZONE
);
