CREATE TABLE payments (
    id                  UUID NOT NULL DEFAULT gen_random_uuid(),
    membership_id       BIGINT NOT NULL,
    idempotency_key     UUID,
    amount              NUMERIC(10,2) NOT NULL CHECK (amount > 0),
    currency            VARCHAR(3) NOT NULL CHECK (currency ~ '^[A-Z]{3}$') DEFAULT 'PEN',
    payment_method      VARCHAR(15) NOT NULL
                        CHECK (payment_method IN (
                            'CASH', 'TRANSFER', 'DIGITAL_WALLET', 'OTHER'
                        )),
    operation_number    VARCHAR(20),
    notes               TEXT,
    status              VARCHAR(10) NOT NULL DEFAULT 'REGISTERED'
                        CHECK (status IN (
                            'REGISTERED', 'CANCELLED'
                        )),
    cancelled_at        TIMESTAMPTZ,
    cancellation_reason TEXT,
    recorded_by         UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT fk_payments_memberships FOREIGN KEY (membership_id) REFERENCES memberships(id) ON DELETE RESTRICT,

    CONSTRAINT chk_payments_lifecycle CHECK (
            (status = 'REGISTERED' AND cancelled_at IS NULL AND cancellation_reason IS NULL) OR
            (status = 'CANCELLED' AND cancelled_at IS NOT NULL))
);

CREATE INDEX idx_payments_membership_id ON payments (membership_id);
CREATE INDEX idx_payments_status_created ON payments (status, created_at DESC);
CREATE UNIQUE INDEX uq_payments_membership_idempotency_key ON payments (membership_id, idempotency_key);