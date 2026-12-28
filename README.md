# CHIFAA (student project, fictional data only)

Android (Kotlin, Compose) + FastAPI + PostgreSQL.

## Install
1. Create `.env`: POSTGRES_USER, POSTGRES_PASSWORD, POSTGRES_DB (never commit it).
2. `docker compose up -d` (port 5434; loads `db/schema.sql`).
3. `python3 -m venv .venv && source .venv/bin/activate && pip install -r api/requirements.txt`
4. `python db/seed.py`
5. `uvicorn main:app --reload --app-dir api` (OpenAPI docs: http://localhost:8000/docs)
6. `adb reverse tcp:8000 tcp:8000`, then run `android/` from Android Studio.

## Tests
`pytest api`; UI tests: `cd android && ./gradlew connectedDebugAndroidTest`

## Design choices
- Multiple-choice fields use association tables (constraints per value, easy aggregation).
- Phone numbers are encrypted; login uses a keyed hash.
- Health data is only read with an active health consent.

## Known limits
- SMS is simulated, HTTP is for debug only (production needs HTTPS).
- Staff two-factor login is not implemented.
- Distress keywords, help resources, some catalogue lists and quiz content are placeholders.
