CREATE TABLE goals (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    goal_type VARCHAR(40) NOT NULL DEFAULT 'Custom',
    name VARCHAR(160) NOT NULL,
    target_amount NUMERIC(22,4) NOT NULL CHECK (target_amount >= 0),
    target_date DATE NOT NULL,
    starting_amount NUMERIC(22,4) NOT NULL DEFAULT 0 CHECK (starting_amount >= 0),
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    onboarding_goal BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_goals_user_id UNIQUE (user_id, id),
    CONSTRAINT ck_goals_status CHECK (status IN ('ACTIVE', 'PAUSED', 'COMPLETED'))
);

CREATE UNIQUE INDEX uq_goals_onboarding_goal
    ON goals (user_id)
    WHERE onboarding_goal = TRUE;

CREATE INDEX idx_goals_user_created ON goals (user_id, created_at DESC);

CREATE TABLE goal_contributions (
    id UUID PRIMARY KEY,
    goal_id UUID NOT NULL REFERENCES goals(id) ON DELETE CASCADE,
    amount NUMERIC(22,4) NOT NULL CHECK (amount > 0),
    contribution_date DATE NOT NULL,
    note VARCHAR(240),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_goal_contributions_goal_date
    ON goal_contributions (goal_id, contribution_date DESC, created_at DESC);

INSERT INTO goals (
    id, user_id, goal_type, name, target_amount, target_date, starting_amount,
    priority, status, onboarding_goal, created_at, updated_at
)
SELECT
    gen_random_uuid(),
    preferences.user_id,
    CASE
        WHEN preferences.goal_category IN ('Emergency fund', 'Bike/Car', 'Home', 'Education',
                                           'Travel', 'Wedding', 'Gadget', 'Custom')
        THEN preferences.goal_category
        ELSE 'Custom'
    END,
    COALESCE(NULLIF(BTRIM(preferences.goal_name), ''), 'Custom goal'),
    COALESCE(preferences.goal_target_amount, 0),
    COALESCE(preferences.goal_target_date, CURRENT_DATE),
    COALESCE(preferences.goal_current_savings, 0),
    'MEDIUM',
    CASE WHEN preferences.goal_completed THEN 'COMPLETED' ELSE 'ACTIVE' END,
    TRUE,
    NOW(),
    NOW()
FROM financial_preferences preferences
WHERE NULLIF(BTRIM(preferences.goal_name), '') IS NOT NULL;
