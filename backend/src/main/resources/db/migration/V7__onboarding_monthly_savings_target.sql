ALTER TABLE financial_preferences
    ADD COLUMN IF NOT EXISTS monthly_savings_target NUMERIC(38,4);
