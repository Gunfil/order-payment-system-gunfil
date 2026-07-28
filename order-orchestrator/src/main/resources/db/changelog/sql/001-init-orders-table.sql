-- changeset init-orders-:001

CREATE TABLE IF NOT EXISTS orders
(
    id                  UUID PRIMARY KEY DEFAULT uuidv7(),
    customer_id         INT8 NOT NULL,
    address             TEXT,
    client_estimate     NUMERIC NOT NULL,
    final_amount        NUMERIC,
    authorized_amount   NUMERIC,
    captured_amount     NUMERIC,
    payment_status      VARCHAR(32) NOT NULL,
    failure_reason      TEXT,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ
);