CREATE TABLE members (
    id                    UUID NOT NULL DEFAULT gen_random_uuid(),
    code                  INT GENERATED ALWAYS AS IDENTITY (START WITH 1001 INCREMENT BY 1) UNIQUE,
    document_type         VARCHAR(15),
    document_number       VARCHAR(15),
    first_name            VARCHAR(50) NOT NULL,
    last_name             VARCHAR(50) NOT NULL,
    email                 VARCHAR(100),
    phone                 VARCHAR(15),
    birth_date            DATE,
    address               TEXT,
    emergency_contact     TEXT,
    active                BOOLEAN NOT NULL DEFAULT TRUE,
    deactivation_reason   TEXT,
    search_name           VARCHAR(100) NOT NULL,
    recorded_by           UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_members PRIMARY KEY (id),
    CONSTRAINT uk_members_document UNIQUE (document_type, document_number),
    CONSTRAINT chk_members_document_type CHECK (document_type IN ('DNI', 'PASSPORT'))
);

CREATE OR REPLACE FUNCTION members_sync_search_name()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.search_name :=
        LOWER(
            public.unaccent(
                BTRIM(
                    CONCAT_WS(
                        ' ',
                        BTRIM(NEW.first_name),
                        BTRIM(NEW.last_name)
                    )
                )
            )
        );
    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_members_sync_search_name
BEFORE INSERT OR UPDATE ON members
FOR EACH ROW
EXECUTE FUNCTION members_sync_search_name();

CREATE INDEX idx_members_search_name_trgm ON members USING GIN (search_name gin_trgm_ops);