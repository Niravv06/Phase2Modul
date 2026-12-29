ALTER TABLE income_sources
    ALTER COLUMN name DROP NOT NULL,
    ALTER COLUMN amount TYPE NUMERIC(38,4),
    ALTER COLUMN estimated_monthly_amount TYPE NUMERIC(38,4),
    ALTER COLUMN business_revenue TYPE NUMERIC(38,4),
    ALTER COLUMN business_expenses TYPE NUMERIC(38,4),
    ALTER COLUMN net_business_profit TYPE NUMERIC(38,4),
    ALTER COLUMN owner_withdrawals TYPE NUMERIC(38,4);
