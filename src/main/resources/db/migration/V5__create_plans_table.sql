CREATE TABLE plans (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name            VARCHAR(50) NOT NULL,
    description     TEXT,
    duration_days   INTEGER NOT NULL CHECK (duration_days > 0),
    price           NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    currency        VARCHAR(3) NOT NULL CHECK (currency ~ '^[A-Z]{3}$') DEFAULT 'PEN',
    active          BOOLEAN NOT NULL DEFAULT true,
    expires_at      TIMESTAMPTZ,
    recorded_by     UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);