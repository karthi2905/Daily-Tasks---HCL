-- =============================================================================
-- Day 22: Bank Transfer Lab — Schema & Seed Accounts
-- Compatible with MySQL 8+ and H2 MODE=MySQL
-- =============================================================================

DROP TABLE IF EXISTS transfer_audit;
DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
    account_id   INT            PRIMARY KEY,
    holder_name  VARCHAR(100)   NOT NULL,
    account_type VARCHAR(30)    NOT NULL,
    balance      DECIMAL(12, 2) NOT NULL,
    updated_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_balance_non_negative CHECK (balance >= 0.00)
);

CREATE TABLE transfer_audit (
    audit_id         INT            AUTO_INCREMENT PRIMARY KEY,
    from_account_id  INT            NOT NULL,
    to_account_id    INT            NOT NULL,
    amount           DECIMAL(12, 2) NOT NULL,
    status           VARCHAR(30)    NOT NULL,
    remarks          VARCHAR(200)   NULL,
    created_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_from FOREIGN KEY (from_account_id) REFERENCES accounts(account_id),
    CONSTRAINT fk_audit_to   FOREIGN KEY (to_account_id)   REFERENCES accounts(account_id)
);

INSERT INTO accounts (account_id, holder_name, account_type, balance) VALUES
    (101, 'Alice Sharma',   'SAVINGS',  10000.00),
    (102, 'Bob Nair',       'CHECKING',  5000.00),
    (103, 'Charlie Verma',  'CORPORATE', 10000.00),
    (104, 'Diana Menon',    'SAVINGS',  10000.00);
