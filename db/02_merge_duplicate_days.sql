-- 02_merge_duplicate_days.sql
-- Merges duplicate day rows into one per user per day, keeping every meal and exercise.
-- The oldest row (lowest id) is kept; children of the others are moved onto it;
-- totals are recomputed; the empty extra rows are deleted.
-- Runs in one transaction: if anything fails, nothing changes.
-- Back up first (Supabase: Database -> Backups, or pg_dump).

BEGIN;

-- ---------- Meals ----------
CREATE TEMP TABLE meal_dupes ON COMMIT DROP AS
SELECT daily_log_id AS dupe_id,
       min(daily_log_id) OVER (PARTITION BY profile_id, log_date) AS keep_id
FROM daily_meal_logs;
DELETE FROM meal_dupes WHERE dupe_id = keep_id;

UPDATE meal_entry m SET daily_log_id = d.keep_id
FROM meal_dupes d WHERE m.daily_log_id = d.dupe_id;

DELETE FROM daily_meal_logs WHERE daily_log_id IN (SELECT dupe_id FROM meal_dupes);

-- Recompute totals for every day (also fixes totals that drifted for other reasons)
UPDATE daily_meal_logs d SET
    total_daily_calories = s.kcal,
    total_daily_protein  = s.protein,
    total_daily_carbs    = s.carbs,
    total_daily_fats     = s.fats
FROM (
    SELECT d2.daily_log_id,
           COALESCE(sum(m.calories), 0) AS kcal,
           COALESCE(sum(m.protein), 0)  AS protein,
           COALESCE(sum(m.carbs), 0)    AS carbs,
           COALESCE(sum(m.fats), 0)     AS fats
    FROM daily_meal_logs d2
    LEFT JOIN meal_entry m ON m.daily_log_id = d2.daily_log_id
    GROUP BY d2.daily_log_id
) s
WHERE d.daily_log_id = s.daily_log_id;

-- ---------- Workouts ----------
CREATE TEMP TABLE workout_dupes ON COMMIT DROP AS
SELECT id AS dupe_id,
       min(id) OVER (PARTITION BY profile_id, log_date) AS keep_id
FROM workout_session;
DELETE FROM workout_dupes WHERE dupe_id = keep_id;

UPDATE exercise_entry e SET session_id = d.keep_id
FROM workout_dupes d WHERE e.session_id = d.dupe_id;

DELETE FROM workout_session WHERE id IN (SELECT dupe_id FROM workout_dupes);

UPDATE workout_session w SET
    total_calories_burned    = s.kcal,
    total_mins_workout_today = s.mins,
    total_hrs_workout_today  = s.mins / 60.0
FROM (
    SELECT w2.id,
           COALESCE(sum(e.calories_burned), 0)  AS kcal,
           COALESCE(sum(e.duration_minutes), 0) AS mins
    FROM workout_session w2
    LEFT JOIN exercise_entry e ON e.session_id = w2.id
    GROUP BY w2.id
) s
WHERE w.id = s.id;

-- ---------- Walking ----------
-- Steps are a running total for the day, not entries, so keep the highest count.
CREATE TEMP TABLE walk_dupes ON COMMIT DROP AS
SELECT id AS dupe_id,
       min(id)    OVER (PARTITION BY profile_id, log_date) AS keep_id,
       max(steps) OVER (PARTITION BY profile_id, log_date) AS max_steps
FROM walking_log;

UPDATE walking_log w SET
    steps           = d.max_steps,
    distance_km     = d.max_steps * 0.762 / 1000,
    calories_burned = d.max_steps * 0.04
FROM walk_dupes d
WHERE w.id = d.keep_id AND d.dupe_id = d.keep_id AND w.steps IS DISTINCT FROM d.max_steps;

DELETE FROM walking_log WHERE id IN (SELECT dupe_id FROM walk_dupes WHERE dupe_id <> keep_id);

-- Check: all three should be 0
SELECT
  (SELECT count(*) FROM (SELECT 1 FROM daily_meal_logs GROUP BY profile_id, log_date HAVING count(*) > 1) x) AS meal_dupes_left,
  (SELECT count(*) FROM (SELECT 1 FROM workout_session GROUP BY profile_id, log_date HAVING count(*) > 1) x) AS workout_dupes_left,
  (SELECT count(*) FROM (SELECT 1 FROM walking_log     GROUP BY profile_id, log_date HAVING count(*) > 1) x) AS walk_dupes_left;

COMMIT;
