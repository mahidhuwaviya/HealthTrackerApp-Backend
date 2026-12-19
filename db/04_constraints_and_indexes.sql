-- 04_constraints_and_indexes.sql
-- One row per user per day, plus indexes on the columns every query filters by.
-- Run AFTER 02_merge_duplicate_days.sql: the unique constraints fail if duplicates remain.
-- Names match the @Table annotations on the entities, so Hibernate sees them as
-- already present and won't try to add them again.
-- Safe to re-run.

BEGIN;

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uk_daily_meal_logs_profile_day') THEN
    ALTER TABLE daily_meal_logs ADD CONSTRAINT uk_daily_meal_logs_profile_day UNIQUE (profile_id, log_date);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uk_workout_session_profile_day') THEN
    ALTER TABLE workout_session ADD CONSTRAINT uk_workout_session_profile_day UNIQUE (profile_id, log_date);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uk_walking_log_profile_day') THEN
    ALTER TABLE walking_log ADD CONSTRAINT uk_walking_log_profile_day UNIQUE (profile_id, log_date);
  END IF;
END $$;

-- The unique constraints above also serve as indexes for (profile_id, log_date)
-- lookups on those three tables. These cover the rest:
CREATE INDEX IF NOT EXISTS idx_water_logs_profile_day   ON water_logs (profile_id, log_date);
CREATE INDEX IF NOT EXISTS idx_meal_entry_daily_log     ON meal_entry (daily_log_id);
CREATE INDEX IF NOT EXISTS idx_exercise_entry_session   ON exercise_entry (session_id);
CREATE INDEX IF NOT EXISTS idx_weight_entry_profile     ON weight_entry (profile_id);

COMMIT;
