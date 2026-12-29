ALTER TABLE financial_profiles
    ADD COLUMN IF NOT EXISTS full_name VARCHAR(160),
    ADD COLUMN IF NOT EXISTS age_range VARCHAR(20),
    ADD COLUMN IF NOT EXISTS date_of_birth DATE,
    ADD COLUMN IF NOT EXISTS employment_status VARCHAR(40),
    ADD COLUMN IF NOT EXISTS occupation VARCHAR(160),
    ADD COLUMN IF NOT EXISTS household_size INTEGER,
    ADD COLUMN IF NOT EXISTS income_sources JSONB NOT NULL DEFAULT '[]'::jsonb,
    ADD COLUMN IF NOT EXISTS expenses JSONB NOT NULL DEFAULT '[]'::jsonb,
    ADD COLUMN IF NOT EXISTS liabilities JSONB NOT NULL DEFAULT '[]'::jsonb,
    ADD COLUMN IF NOT EXISTS financial_assets JSONB NOT NULL DEFAULT '[]'::jsonb;

ALTER TABLE financial_preferences
    ADD COLUMN IF NOT EXISTS country VARCHAR(100),
    ADD COLUMN IF NOT EXISTS primary_currency VARCHAR(3),
    ADD COLUMN IF NOT EXISTS base_currency VARCHAR(3),
    ADD COLUMN IF NOT EXISTS display_currency VARCHAR(3),
    ADD COLUMN IF NOT EXISTS preferred_language VARCHAR(40),
    ADD COLUMN IF NOT EXISTS timezone VARCHAR(80),
    ADD COLUMN IF NOT EXISTS date_format VARCHAR(40),
    ADD COLUMN IF NOT EXISTS number_format VARCHAR(40);

CREATE TABLE IF NOT EXISTS exchange_rates (
    base_currency VARCHAR(3) NOT NULL,
    target_currency VARCHAR(3) NOT NULL,
    rate NUMERIC(18,8) NOT NULL,
    effective_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (base_currency, target_currency)
);
