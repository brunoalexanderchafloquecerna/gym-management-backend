CREATE TABLE member_accesses (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    member_id           BIGINT NOT NULL REFERENCES members(id) ON DELETE RESTRICT,
    status              VARCHAR(10),
    rejection_reason    TEXT,
    recorded_by         UUID REFERENCES users(id) ON DELETE SET NULL,
    accessed_at         TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_accesses_status CHECK (status IN ('ACCEPTED', 'REJECTED')),
    CONSTRAINT chk_attendances_rejection_reason CHECK (
        (status = 'ACCEPTED' AND rejection_reason IS NULL) OR
        (status = 'REJECTED' AND rejection_reason IS NOT NULL AND length(trim(rejection_reason)) > 0))
);

CREATE INDEX idx_member_accesses_datetime ON member_accesses (accessed_at DESC);
CREATE INDEX idx_member_accesses_member_datetime ON member_accesses (member_id, accessed_at DESC);
