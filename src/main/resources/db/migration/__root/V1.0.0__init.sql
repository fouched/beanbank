-- 1. Module Schemas
CREATE SCHEMA IF NOT EXISTS user_mgmt;
CREATE SCHEMA IF NOT EXISTS account_mgmt;
CREATE SCHEMA IF NOT EXISTS transaction_mgmt;
CREATE SCHEMA IF NOT EXISTS security_mgmt;
CREATE SCHEMA IF NOT EXISTS notification_mgmt;

-- 2. Shared Trigger Function for updated_at
CREATE OR REPLACE FUNCTION public.set_updated_at()
    RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 3. Spring Modulith 2.x Transactional Event Outbox - lives in public schema by default
CREATE TABLE IF NOT EXISTS public.event_publication (
    id                      UUID NOT NULL,
    listener_id             TEXT NOT NULL,
    event_type              TEXT NOT NULL,
    serialized_event        TEXT NOT NULL,
    publication_date        TIMESTAMPTZ NOT NULL,
    completion_date         TIMESTAMPTZ,
    status                  VARCHAR(30),
    completion_attempts     INT NOT NULL DEFAULT 0,
    last_resubmission_date  TIMESTAMPTZ,
    PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_event_publication_by_completion_date
    ON public.event_publication (completion_date);

CREATE INDEX IF NOT EXISTS idx_event_publication_by_status
    ON public.event_publication (status);
