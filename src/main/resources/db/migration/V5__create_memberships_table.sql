CREATE TABLE memberships (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    member_id       UUID NOT NULL REFERENCES members(id) ON DELETE RESTRICT,
    plan_id         BIGINT NOT NULL REFERENCES plans(id) ON DELETE RESTRICT,
    duration_days   INTEGER NOT NULL CHECK (duration_days > 0),
    agreed_amount   NUMERIC(10,2) NOT NULL CHECK (agreed_amount >= 0),
    currency        VARCHAR(3) NOT NULL CHECK (currency ~ '^[A-Z]{3}$') DEFAULT 'PEN',
    start_date      DATE NOT NULL,
    end_date        DATE NOT NULL,
    status          VARCHAR(10) NOT NULL DEFAULT 'PENDING'
                    CHECK (status IN (
                        'PENDING', 'ACTIVE', 'EXPIRED', 'CANCELLED'
                    )),
    notes           TEXT,
    recorded_by     UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_memberships_dates CHECK (end_date > start_date)
);

CREATE INDEX idx_memberships_member_dates ON memberships (member_id, start_date DESC);
CREATE INDEX idx_memberships_plan_id ON memberships (plan_id);