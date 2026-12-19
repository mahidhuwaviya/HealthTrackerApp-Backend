-- 01_diagnostics.sql
-- READ ONLY. Shows what the later scripts would change. Safe to run any time.

-- 1. Duplicate "day" rows (should be one per user per day)
SELECT 'daily_meal_logs' AS tbl, profile_id, log_date, count(*) AS rows_for_day
FROM daily_meal_logs GROUP BY profile_id, log_date HAVING count(*) > 1
UNION ALL
SELECT 'workout_session', profile_id, log_date, count(*)
FROM workout_session GROUP BY profile_id, log_date HAVING count(*) > 1
UNION ALL
SELECT 'walking_log', profile_id, log_date, count(*)
FROM walking_log GROUP BY profile_id, log_date HAVING count(*) > 1
ORDER BY 1, 2, 3;

-- 2. Day totals that no longer match their entries (meals)
SELECT d.daily_log_id, d.profile_id, d.log_date,
       d.total_daily_calories AS stored_kcal,
       COALESCE(sum(m.calories), 0) AS actual_kcal
FROM daily_meal_logs d
LEFT JOIN meal_entry m ON m.daily_log_id = d.daily_log_id
GROUP BY d.daily_log_id
HAVING abs(COALESCE(d.total_daily_calories, 0) - COALESCE(sum(m.calories), 0)) > 0.01;

-- 3. Profiles that were probably saved in lbs and shrunk by the old bug.
--    The bug stored  current_weight_kg = real_kg * 0.453592  and switched weight_unit to 'kg'.
--    target_weight_kg was never converted, so for these users target / current is ~2.2x.
--    This is a GUESS: check each row before fixing it in 03_fix_lbs_weights.sql.
SELECT p.user_profile_data_id,
       p.age,
       p.current_height_cm,
       round(p.current_weight_kg::numeric, 1)              AS stored_weight_kg,
       round(p.target_weight_kg::numeric, 1)               AS target_weight_kg,
       round(p.bmi::numeric, 1)                            AS stored_bmi,
       round((p.current_weight_kg / 0.453592)::numeric, 1) AS likely_real_kg,
       round((p.current_weight_kg / 0.453592
              / power(p.current_height_cm / 100.0, 2))::numeric, 1) AS likely_real_bmi
FROM user_profile_data p
WHERE p.current_weight_kg > 0
  AND p.current_height_cm > 0
  AND p.target_weight_kg / p.current_weight_kg BETWEEN 1.6 AND 2.9
  AND p.bmi < 16
ORDER BY p.user_profile_data_id;
