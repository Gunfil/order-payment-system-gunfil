CREATE TABLE IF NOT EXISTS tasks
(
    id              BIGSERIAL PRIMARY KEY,
    order_id        UUID NOT NULL,
    status          VARCHAR(32) NOT NULL,
    attempts        INTEGER NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ,
    locked_until    TIMESTAMPTZ,
    step            VARCHAR(32),
    message         TEXT,
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ
);

CREATE INDEX idx_tasks_pick ON tasks (status, created_at)
    WHERE status IN ('NEW', 'FAILED_RETRYABLE', 'IN_PROGRESS');