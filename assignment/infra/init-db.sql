CREATE TABLE public.customer_account_profile (
    id SERIAL PRIMARY KEY,
    customer_id TEXT NOT NULL,
    account_id TEXT NOT NULL,
    name TEXT NOT NULL,
    minor_flag CHAR(1) CHECK (minor_flag IN ('Y','N')),
    employee_flag CHAR(1) CHECK (employee_flag IN ('Y','N')),
    ingest_ts TIMESTAMPTZ DEFAULT NOW()
);
