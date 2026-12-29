ALTER TABLE financial_profiles
    ALTER COLUMN monthly_income TYPE NUMERIC(22,4),
    ALTER COLUMN monthly_expenses TYPE NUMERIC(22,4),
    ALTER COLUMN monthly_emis TYPE NUMERIC(22,4),
    ALTER COLUMN obligations TYPE NUMERIC(22,4),
    ALTER COLUMN existing_savings TYPE NUMERIC(22,4),
    ALTER COLUMN suggested_savings TYPE NUMERIC(22,4);

CREATE TABLE IF NOT EXISTS income_sources (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(160) NOT NULL,
    category VARCHAR(40) NOT NULL,
    amount NUMERIC(22,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    frequency VARCHAR(40) NOT NULL,
    next_payment_date DATE,
    main_income BOOLEAN NOT NULL DEFAULT FALSE,
    description VARCHAR(500),
    estimated_monthly_amount NUMERIC(22,4),
    business_revenue NUMERIC(22,4),
    business_expenses NUMERIC(22,4),
    net_business_profit NUMERIC(22,4),
    owner_withdrawals NUMERIC(22,4),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_income_sources_user ON income_sources(user_id);
