# Database maintenance scripts

One-off scripts for the production Postgres. The app itself doesn't run them.
Run them in the Supabase SQL editor or with `psql`, **after taking a backup**, in this order:

| # | Script | Changes data? | What it does |
|---|--------|---------------|--------------|
| 1 | `01_diagnostics.sql` | No | Lists duplicate day rows, day totals that don't match their entries, and profiles that look shrunk by the old lbs bug. |
| 2 | `02_merge_duplicate_days.sql` | Yes (one transaction) | Merges duplicate meal / workout / walking days into one row per user per day. No meal or exercise is lost; totals are recomputed. |
| 3 | `03_fix_lbs_weights.sql` | Yes, only the ids you list | Restores the real weight for profiles you confirmed from step 1. Running it again won't change those rows a second time. |
| 4 | `04_constraints_and_indexes.sql` | Schema only | Adds the one-row-per-day unique constraints and lookup indexes. Must come after step 2. |
| 5 | `05_enable_rls.sql` | Security setting | Enables Row Level Security on every public table so Supabase's public REST API can't read them. **Read the warning at the top first.** |

## Deploying the backend before running these

The entities now declare the same constraints and indexes (`@Table`). With `ddl-auto=update`:

- The **indexes** are created automatically on the next start.
- The **unique constraints** are tried on each start. Hibernate silently skips them while duplicates still exist, and the app starts normally. After step 2 they get added, either by step 4 or by the next restart.

So deploying first and cleaning up later is safe, in either order.

All five scripts were tested on a throwaway Postgres 16 with the schema Hibernate generates and seeded duplicates. They were not run against production.
