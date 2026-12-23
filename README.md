# HealthTrack: Backend

[![CI](https://github.com/mahidhuwaviya/HealthTrackerApp-Backend/actions/workflows/ci.yml/badge.svg)](https://github.com/mahidhuwaviya/HealthTrackerApp-Backend/actions/workflows/ci.yml)

REST API for **HealthTrack**, a personal health tracker where users log meals, workouts, water and steps and see daily and date-range summaries of calories and activity.

- **Live app:** https://health-tracker-app-frontend.vercel.app/
- **Demo login:** `testing1@yopmail.com` / `testing1@yopmail.com` (shared demo account with two weeks of sample meals, workouts, water and steps)
- **Frontend repo:** [HealthTrackerApp-Frontend](https://github.com/mahidhuwaviya/HealthTrackerApp-Frontend)

> The backend runs on Render's free tier and sleeps when idle, so the first request after a quiet period can take up to a minute.

## Features

- **Accounts:** email and password sign-up with an emailed one-time code, Google sign-in, forgot password, email change and account deletion
- **Meals:** food search through the USDA FoodData Central API, with calories and macros for each logged food
- **Workouts:** exercise search through ExerciseDB, with calories burned estimated from MET values, duration and body weight
- **Water and steps:** quick logging, plus deleting individual entries
- **Dashboard:** today's totals and summaries for any date range, using the user's own timezone to decide what "today" is
- **Profile:** body stats, goals and a daily calorie target (weight is also used for workout calories)
- **Admin:** list users, view a user's daily data and delete user data (admin role only)

## Tech stack

| Layer | Technology |
|---|---|
| Language and framework | Java 21, Spring Boot 3.4 (Web, Data JPA, Security, OAuth2 Client) |
| Database | PostgreSQL, hosted on Supabase |
| Auth | JWT in an HttpOnly cookie, Google OAuth2, email codes sent through Supabase Auth |
| External APIs | USDA FoodData Central (food), ExerciseDB on RapidAPI (exercises) |
| Tests | JUnit 5, Mockito, Spring Security Test |
| Deployment | Docker on Render (backend), Vercel (frontend) |

## Architecture

```text
React + Vite frontend (Vercel)
        │  HTTPS, JWT in an HttpOnly cookie
        ▼
Spring Boot API (Render)
  controller → dao/daoImpl → repo (Spring Data JPA)
        │
        ├── PostgreSQL (Supabase)
        ├── Supabase Auth: sends and checks email codes
        ├── Google OAuth2: sign-in
        ├── USDA FoodData Central: food search
        └── ExerciseDB (RapidAPI): exercise search
```

Code layout (`src/main/java/com/health`):

| Package | Contents |
|---|---|
| `controller` | REST endpoints |
| `dao`, `daoImpl` | Business logic |
| `repo` | Spring Data JPA repositories |
| `pojo` | JPA entities |
| `dto` | Request and response objects |
| `services` | JWT, email codes, rate limiting, USDA and ExerciseDB clients, keep-alive |
| `config`, `filter` | Spring Security, CORS, the Google sign-in cookie, the JWT filter, the global exception handler |

## API overview

| Area | Base path | Endpoints |
|---|---|---|
| Auth | `/api/auth` | `userRegistration`, `userVerification` (login), `google-auth`, `getOtp`, `UpdatePassword`, `UpdateEmail` |
| User | `/api` | `userInfo`, `userData`, `updateUserName`, `userAccountDelete` |
| Profile | `/api/userProfileData` | `submit`, `update`, `getUserProfileData` |
| Dashboard | `/api/dashboard` | `summary/today`, `summary/getParticularSummary` (date range) |
| Meals | `/api/meal` | `search`, `logMeal`, `mealLogSummary`, `deleteParticularEntry` |
| Workouts | `/api/workouts` | `search`, `logExercise`, `deleteParticularEntry` |
| Water | `/api/water` | `waterLog`, `deleteParticularEntry` |
| Steps | `/api/walking` | `sync` |
| Admin | `/api/admin` | `getAllUsers`, `getUser`, `getUsersDailyData`, `deleteUserData` |
| Health check | `/api/health` | Used by the keep-alive ping |

## Security hardening (December 2026)

A full security review of the API led to these fixes:

- **Access control (IDOR):** account deletion and email change only act on the logged-in user's own account, and deleting a water, meal or workout entry checks that it belongs to that user.
- **Account takeover:** accounts created through Google sign-in used to share one password, so anyone who knew it could log in as any Google user. Each new Google account now gets its own random password, and existing accounts were migrated.
- **Verified sign-up:** registration checks the emailed one-time code before it creates the account.
- **No account lookup through password reset:** asking for a reset code gives the same answer whether or not the email has an account, so the API can't be used to find out who is registered.
- **Signed OAuth cookie:** the Google sign-in state cookie is signed with HMAC-SHA256, and its contents are only read after the signature checks out.
- **Rate limiting:** sending codes is limited per email, per client and app-wide, and checking codes is limited per email, returning `429` with `Retry-After`.
- **No secrets in logs:** removed debug output that printed passwords, tokens and request bodies.
- **Data integrity:** one row per user per day for meals, workouts and walking, plus database constraints, indexes and row-level security (see [`db/`](db/README.md)). Two requests that create the same day at once no longer fail: the second one retries and reuses the row. Entries can't be logged for days that haven't happened yet in the user's timezone.
- **Dependencies:** upgraded to Spring Boot 3.4.5 (Spring Security 6.4.5, CVE-2025-22228).
- **Tests and CI:** unit tests for the auth fixes, rate limiting, the signed cookie and data handling, run by GitHub Actions on every push and pull request, and by the Docker build before every deploy.

## Run locally

**Requirements:** JDK 21 and a PostgreSQL database (local or Supabase). Maven isn't needed because the wrapper is included.

```bash
git clone https://github.com/mahidhuwaviya/HealthTrackerApp-Backend.git
cd HealthTrackerApp-Backend
cp example.env .env        # then fill in the values
./mvnw spring-boot:run     # Windows: mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080`. Spring reads `.env` from the folder you run it in, and real environment variables override it. CORS allows `http://localhost:5000` (the frontend dev server) and the Vercel site, as set in `SecurityConfig`.

Main variables (see [`example.env`](example.env) for the full list):

| Variable | Purpose |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection |
| `JWT_SECRET` | Signs login tokens (Base64, at least 32 bytes) |
| `APP_PEPPER` | Added to passwords before hashing |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Google sign-in |
| `FRONTEND_URL` | Where to send users after Google sign-in |
| `SUPABASE_URL`, `SUPABASE_ANON_KEY` | Email one-time codes |
| `USDA_API_KEY` | Food search (`DEMO_KEY` works for light testing) |
| `EXERCISE_API_KEY` | Exercise search (RapidAPI) |

### Tests

```bash
./mvnw test
```

The unit tests need no database or API keys. `HealthTrackSpringApplicationTests.contextLoads` starts the whole app, so it only runs when `DB_URL` is set as an environment variable (not just in `.env`):

```bash
DB_URL=jdbc:postgresql://localhost:5432/healthtracker ./mvnw test
```

GitHub Actions ([`.github/workflows/ci.yml`](.github/workflows/ci.yml)) builds the jar and runs the tests on every push to `main` and every pull request.

### Docker

```bash
docker build -t healthtrack-backend .
docker run -p 8080:8080 --env-file .env healthtrack-backend
```

The image build runs the unit tests (`mvn clean package`), so a deploy with failing tests stops at the build step.
