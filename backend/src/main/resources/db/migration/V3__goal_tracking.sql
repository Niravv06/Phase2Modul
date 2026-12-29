ALTER TABLE financial_preferences
    ADD COLUMN IF NOT EXISTS goal_name VARCHAR(160),
    ADD COLUMN IF NOT EXISTS goal_category VARCHAR(40),
    ADD COLUMN IF NOT EXISTS goal_target_amount NUMERIC(14,2),
    ADD COLUMN IF NOT EXISTS goal_target_date DATE,
    ADD COLUMN IF NOT EXISTS goal_monthly_contribution NUMERIC(14,2),
    ADD COLUMN IF NOT EXISTS goal_current_savings NUMERIC(14,2),
    ADD COLUMN IF NOT EXISTS goal_completed BOOLEAN NOT NULL DEFAULT FALSE;
