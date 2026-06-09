CREATE TABLE stm.statement
(
    id              BIGSERIAL    PRIMARY KEY,
    statement_id    VARCHAR(36)  NOT NULL,
    customer_id     VARCHAR(64)  NOT NULL,
    from_date       DATE         NOT NULL,
    to_date         DATE         NOT NULL,
    storage_path    VARCHAR(512) NOT NULL,
    file_size_bytes BIGINT       NOT NULL,
    status          VARCHAR(32)  NOT NULL,
    created_at      TIMESTAMP    NOT NULL,
    CONSTRAINT uk_statement_statement_id UNIQUE (statement_id)
);

CREATE INDEX idx_statement_customer ON stm.statement (customer_id);
CREATE INDEX idx_statement_customer_period ON stm.statement (customer_id, from_date, to_date);
