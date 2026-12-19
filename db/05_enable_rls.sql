-- 05_enable_rls.sql
-- Only matters if this database is on Supabase (or anything else that exposes tables
-- through an auto-generated API such as PostgREST).
--
-- Why: Supabase publishes every table in the "public" schema at
--   https://<project>.supabase.co/rest/v1/<table>
-- and the "anon" key that reaches it is public by design. With RLS off, anyone holding
-- that key can read and write user_info (emails, password hashes) and all health data.
-- The app never uses that API: the Spring backend connects to Postgres directly.
--
-- Turning RLS on with NO policies means "deny everything" for the anon/authenticated
-- API roles, which is what we want.
--
-- !! Before running, check the backend is not locked out too !!
-- Table OWNERS bypass RLS (unless FORCE is set, which this script does not do), and so
-- do roles with BYPASSRLS. Run the check below and compare with the username in the
-- backend's DB_URL / DB_USERNAME. On Supabase that is normally "postgres", which owns
-- the tables. If the backend role is neither owner nor bypassrls, DON'T run this script
-- as is: every query from the app would return nothing.

-- Check (read-only):
SELECT c.relname AS table_name, pg_get_userbyid(c.relowner) AS owner, c.relrowsecurity AS rls_on
FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE n.nspname = 'public' AND c.relkind = 'r'
ORDER BY 1;

SELECT rolname, rolbypassrls FROM pg_roles WHERE rolname = current_user;

-- Enable RLS on every table in public (covers the element-collection tables too):
DO $$
DECLARE t record;
BEGIN
  FOR t IN SELECT tablename FROM pg_tables WHERE schemaname = 'public' LOOP
    EXECUTE format('ALTER TABLE public.%I ENABLE ROW LEVEL SECURITY', t.tablename);
  END LOOP;
END $$;

-- Hibernate (ddl-auto=update) creates future tables without RLS: re-run this script
-- after a release that adds an entity.
