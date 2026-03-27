CREATE TABLE accounts (
    id          BIGSERIAL PRIMARY KEY,
    owner_name  VARCHAR(100) NOT NULL,
    balance     DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    currency    VARCHAR(3) NOT NULL DEFAULT 'USD',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payments (
    id               BIGSERIAL PRIMARY KEY,
    from_account_id  BIGINT REFERENCES accounts(id),
    to_account_id    BIGINT REFERENCES accounts(id),
    amount           DECIMAL(15,2) NOT NULL,
    idempotency_key  VARCHAR(255) UNIQUE NOT NULL,
    status           VARCHAR(20) DEFAULT 'COMPLETED',
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO accounts (owner_name, balance, currency)
VALUES ('Alice', 10000.00, 'USD');

INSERT INTO accounts (owner_name, balance, currency)
VALUES ('Bob', 5000.00, 'USD');