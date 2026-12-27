import hashlib
import hmac
import secrets
import time
from datetime import datetime, timedelta, timezone
from pathlib import Path
from typing import Literal

import bcrypt
import jwt
import psycopg
from cryptography.fernet import Fernet
from fastapi import Depends, FastAPI, HTTPException
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from psycopg.rows import dict_row
from pydantic import BaseModel, Field

ENV = dict(line.strip().split("=", 1)
           for line in (Path(__file__).resolve().parent.parent / ".env").read_text().splitlines()
           if "=" in line and not line.startswith("#"))
KEY = ENV["DATA_KEY"].encode()
JWT_SECRET = hmac.new(KEY, b"jwt", hashlib.sha256).hexdigest()
fernet = Fernet(KEY)
codes: dict = {}  # phone -> (code, expiry, tries); simulated SMS
bearer = HTTPBearer()
app = FastAPI(title="CHIFAA API")


def db():
    with psycopg.connect(host="localhost", port=int(ENV.get("DB_PORT", 5434)),
                         dbname=ENV["POSTGRES_DB"], user=ENV["POSTGRES_USER"],
                         password=ENV["POSTGRES_PASSWORD"], row_factory=dict_row) as conn:
        yield conn


def phone_hash(phone):
    return hmac.new(KEY, phone.encode(), hashlib.sha256).hexdigest()


def token(sub, role):
    exp = datetime.now(timezone.utc) + timedelta(hours=1)
    return {"access_token": jwt.encode({"sub": str(sub), "role": role, "exp": exp}, JWT_SECRET, "HS256")}


def claims(cred: HTTPAuthorizationCredentials = Depends(bearer)):
    try:
        return jwt.decode(cred.credentials, JWT_SECRET, algorithms=["HS256"])
    except jwt.PyJWTError:
        raise HTTPException(401, "Invalid or expired token")


def current_user(c=Depends(claims), conn=Depends(db)):
    if c["role"] != "user" or not conn.execute(
            "SELECT 1 FROM users WHERE user_pid = %s", [c["sub"]]).fetchone():
        raise HTTPException(403, "Users only")
    return c["sub"]


def require_role(*roles):
    def check(c=Depends(claims), conn=Depends(db)):
        row = conn.execute("SELECT role FROM staff WHERE staff_id = %s AND active",
                           [c["sub"]]).fetchone()
        if not row or row["role"] not in roles:
            raise HTTPException(403, "Forbidden")
        return c["sub"]
    return check


def health_version(user=Depends(current_user), conn=Depends(db)):
    row = conn.execute(
        """SELECT consent_version FROM consents
           WHERE user_pid = %s AND consent_purpose = 'Health data' AND consent_status = 'Given'""",
        [user]).fetchone()
    if not row:
        raise HTTPException(403, "Health consent required")
    return row["consent_version"]


def add_consent(conn, user, purpose):
    conn.execute("SELECT pg_advisory_xact_lock(1)")  # no duplicate ids
    n = conn.execute("SELECT coalesce(max(substr(consent_id, 4)::int), 0) + 1 AS n FROM consents").fetchone()["n"]
    conn.execute(
        """INSERT INTO consents (consent_id, user_pid, consent_purpose, consent_version,
           consent_status, given_at, capture_method)
           VALUES (%s, %s, %s, 'v1.0', 'Given', now(), 'In-app')""",
        [f"CS-{n:05}", user, purpose])


# ---------- user authentication ----------
class Phone(BaseModel):
    phone: str = Field(pattern=r"^\d{8}$")


class Login(Phone):
    code: str


class Register(Login):
    age_confirmed: bool
    age_band: Literal["18–29", "30–39", "40–49", "50–59", "60+"]
    governorate: str = Field(pattern=r"^TN-\d{2}$")
    language: Literal["Darija", "French", "MSA", "Mixed"]
    consent_service: bool
    consent_health: bool = False
    consent_survey: bool = False


def check_code(phone, code):
    saved, expiry, tries = codes.get(phone, ("", 0, 0))
    if time.time() > expiry or tries >= 5:
        raise HTTPException(401, "Code expired")
    codes[phone] = (saved, expiry, tries + 1)
    if not hmac.compare_digest(saved.encode(), code.encode()):
        raise HTTPException(401, "Wrong code")
    del codes[phone]


@app.post("/auth/code")
def send_code(body: Phone):
    code = f"{secrets.randbelow(10**6):06}"
    codes[body.phone] = (code, time.time() + 300, 0)
    return {"simulated_sms": code}  # demo only


@app.post("/auth/register", status_code=201)
def register(body: Register, conn=Depends(db)):
    if not body.age_confirmed:
        raise HTTPException(403, "Reserved for adults. Please talk to a trusted adult or a doctor.")
    if not body.consent_service:
        raise HTTPException(400, "Service consent required")
    check_code(body.phone, body.code)
    if conn.execute("SELECT 1 FROM identities WHERE phone_hash = %s", [phone_hash(body.phone)]).fetchone():
        raise HTTPException(409, "Account already exists")
    user = conn.execute(
        """INSERT INTO users (age_band, governorate, preferred_language, access_channel, age_confirmed_18plus)
           VALUES (%s, %s, %s, 'App', TRUE) RETURNING user_pid""",
        [body.age_band, body.governorate, body.language]).fetchone()["user_pid"]
    conn.execute("INSERT INTO identities (user_pid, phone_number_enc, phone_hash) VALUES (%s, %s, %s)",
                 [user, fernet.encrypt(body.phone.encode()), phone_hash(body.phone)])
    for wanted, purpose in ((True, "Service use"), (body.consent_health, "Health data"),
                            (body.consent_survey, "Survey")):
        if wanted:
            add_consent(conn, user, purpose)
    conn.commit()
    return token(user, "user")


@app.post("/auth/login")
def login(body: Login, conn=Depends(db)):
    check_code(body.phone, body.code)
    row = conn.execute("SELECT user_pid FROM identities WHERE phone_hash = %s",
                       [phone_hash(body.phone)]).fetchone()
    if not row:
        raise HTTPException(404, "No account")
    conn.execute("UPDATE users SET last_active_date = CURRENT_DATE WHERE user_pid = %s", [row["user_pid"]])
    conn.commit()
    return token(row["user_pid"], "user")


# ---------- consents and health ----------
@app.get("/me/consents")
def my_consents(user=Depends(current_user), conn=Depends(db)):
    return conn.execute("SELECT * FROM consents WHERE user_pid = %s ORDER BY given_at", [user]).fetchall()


@app.post("/me/consents/{purpose}", status_code=201)
def give(purpose: Literal["Health data", "Survey"], user=Depends(current_user), conn=Depends(db)):
    conn.execute("SELECT pg_advisory_xact_lock(1)")
    if not conn.execute("""SELECT 1 FROM consents WHERE user_pid = %s AND consent_purpose = %s
                           AND consent_status = 'Given'""", [user, purpose]).fetchone():
        add_consent(conn, user, purpose)
        conn.commit()
    return {"status": "Given"}


@app.delete("/me/consents/{consent_id}")
def withdraw(consent_id: str, user=Depends(current_user), conn=Depends(db)):
    done = conn.execute(
        """UPDATE consents SET consent_status = 'Withdrawn', withdrawn_at = now()
           WHERE consent_id = %s AND user_pid = %s AND consent_status = 'Given'""",
        [consent_id, user]).rowcount
    if not done:
        raise HTTPException(404, "Not found")
    conn.commit()
    return {"status": "Withdrawn"}


class Health(BaseModel):
    cancer_type: Literal["Breast", "Cervical", "Other", "Prefer not to say"] = "Prefer not to say"
    diagnosis_year: int | None = Field(None, ge=1950, le=datetime.now().year)
    fertility_info_interest: bool | None = None


@app.get("/me/health")
def read_health(_=Depends(health_version), user=Depends(current_user), conn=Depends(db)):
    return conn.execute("SELECT * FROM health_profiles WHERE user_pid = %s", [user]).fetchone() or {}


@app.put("/me/health")
def save_health(body: Health, version=Depends(health_version), user=Depends(current_user), conn=Depends(db)):
    conn.execute(
        """INSERT INTO health_profiles (user_pid, cancer_type, diagnosis_year,
             fertility_info_interest, health_consent_version) VALUES (%s, %s, %s, %s, %s)
           ON CONFLICT (user_pid) DO UPDATE SET cancer_type = EXCLUDED.cancer_type,
             diagnosis_year = EXCLUDED.diagnosis_year,
             fertility_info_interest = EXCLUDED.fertility_info_interest,
             health_consent_version = EXCLUDED.health_consent_version, updated_at = now()""",
        [user, body.cancer_type, body.diagnosis_year, body.fertility_info_interest, version])
    conn.commit()
    return {"saved": True}


# ---------- staff ----------
class Staff(BaseModel):
    login: str
    password: str = Field(max_length=72)


@app.post("/staff/login")
def staff_login(body: Staff, conn=Depends(db)):
    row = conn.execute("SELECT * FROM staff WHERE login = %s AND active", [body.login]).fetchone()
    if not row or not bcrypt.checkpw(body.password.encode(), row["password_hash"].encode()):
        raise HTTPException(401, "Wrong credentials")
    return token(row["staff_id"], row["role"])


@app.get("/staff/safety-events")
def safety_events(staff=Depends(require_role("Safety reviewer")), conn=Depends(db)):
    rows = conn.execute(
        """SELECT * FROM safety_events ORDER BY
           array_position(ARRAY['Critical','High','Medium','Low']::varchar[], severity), flagged_at""").fetchall()
    conn.execute("""INSERT INTO access_log (staff_id, table_name, record_ref, action, purpose)
                    VALUES (%s, 'safety_events', 'list', 'Read', 'Safety follow-up')""", [staff])
    conn.commit()
    return rows


# M2 and M3 (imported last: m2m3 uses the helpers above)
from m2m3 import router as m2m3_router  # noqa: E402

app.include_router(m2m3_router)

from m4m6 import router as m4m6_router  # noqa: E402

app.include_router(m4m6_router)

from m5 import router as m5_router  # noqa: E402

app.include_router(m5_router)

from m7 import router as m7_router  # noqa: E402

app.include_router(m7_router)

from backoffice import router as staff_router  # noqa: E402

app.include_router(staff_router)

from bonus import router as bonus_router  # noqa: E402

app.include_router(bonus_router)
