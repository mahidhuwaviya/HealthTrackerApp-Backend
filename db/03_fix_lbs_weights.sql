-- 03_fix_lbs_weights.sql
-- Repairs weights shrunk by the old double lbs->kg conversion.
--
-- The database doesn't record who was affected, so this can't be automatic:
--   1. Run section 3 of 01_diagnostics.sql and look at each candidate.
--      A likely_real_kg / likely_real_bmi that looks normal for the person = affected.
--   2. Put the confirmed ids in the list below and run this script.
-- (Alternatively, ask affected users to re-save their profile; the fixed app stores it correctly.)
--
-- Running it twice on the same id would multiply again, so the WHERE re-checks the
-- same signs as the diagnostic and skips rows that already look fixed.

BEGIN;

UPDATE user_profile_data p SET
    current_weight_kg = p.current_weight_kg / 0.453592,
    weight_unit       = 'lbs',
    bmi               = (p.current_weight_kg / 0.453592) / power(p.current_height_cm / 100.0, 2)
WHERE p.user_profile_data_id IN (
        -- PUT CONFIRMED IDS HERE, e.g. 12, 57
        -1
      )
  AND p.current_height_cm > 0
  AND p.bmi < 16
  AND p.target_weight_kg / p.current_weight_kg BETWEEN 1.6 AND 2.9
RETURNING p.user_profile_data_id, round(p.current_weight_kg::numeric, 1) AS weight_kg, round(p.bmi::numeric, 1) AS bmi;

COMMIT;
