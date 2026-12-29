-- Goals store numeric amounts without a currency column, so this corrects display metadata only.
UPDATE financial_preferences preferences
SET currency = 'INR',
    primary_currency = 'INR',
    base_currency = 'INR',
    display_currency = 'INR',
    updated_at = NOW()
FROM financial_profiles profile
WHERE preferences.user_id = profile.user_id
  AND UPPER(BTRIM(COALESCE(NULLIF(BTRIM(preferences.country), ''), profile.country, ''))) = 'INDIA'
  AND UPPER(preferences.currency) = 'USD'
  AND preferences.primary_currency IS NULL
  AND preferences.base_currency IS NULL
  AND preferences.display_currency IS NULL;

UPDATE user_profiles user_profile
SET currency = 'INR',
    updated_at = NOW()
FROM financial_preferences preferences
JOIN financial_profiles profile ON profile.user_id = preferences.user_id
WHERE user_profile.user_id = preferences.user_id
  AND UPPER(BTRIM(COALESCE(NULLIF(BTRIM(preferences.country), ''), profile.country, ''))) = 'INDIA'
  AND UPPER(user_profile.currency) = 'USD'
  AND UPPER(preferences.currency) = 'INR';
