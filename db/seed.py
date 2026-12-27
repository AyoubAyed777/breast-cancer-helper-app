"""Fill the CHIFAA database with reproducible FICTIONAL data.
Run from the project root:  python db/seed.py
"""
import hashlib
import hmac
import os
import random
import uuid
from datetime import datetime, timedelta, timezone
from pathlib import Path

import bcrypt
import psycopg
from cryptography.fernet import Fernet

ENV = Path(__file__).resolve().parent.parent / ".env"


def load_env():
    env = dict(line.strip().split("=", 1) for line in ENV.read_text().splitlines()
               if "=" in line and not line.startswith("#"))
    if "DATA_KEY" not in env:  # encryption key, created once, never committed
        env["DATA_KEY"] = Fernet.generate_key().decode()
        with ENV.open("a") as f:
            f.write(f"\nDATA_KEY={env['DATA_KEY']}\n")
    return env


rng = random.Random(42)
NOW = datetime(2026, 12, 1, tzinfo=timezone.utc)
pick = rng.choice

GOVS = [f"TN-{n}" for n in (11, 12, 13, 14, 21, 22, 23, 31, 32, 33, 34, 41,
                            42, 43, 51, 52, 53, 61, 71, 72, 73, 81, 82, 83)]
LANGS = ["Darija", "French", "MSA"]
TOPICS = ["Treatment", "Side effects", "Nutrition", "Emotional support", "Fertility", "Rights"]
BANDS = ["<1 yr", "1–2 yrs", "3–5 yrs", ">5 yrs"]
# Placeholders until the supervisor provides catalogue v0.5
SIDE_EFFECTS = ["Fatigue", "Nausea", "Pain", "Hair loss", "Insomnia", "Anxiety"]
PHASES = ["Diagnosis", "Treatment", "Follow-up", "Survivorship"]
SERVICES = ["Oncology", "Psychological", "Legal", "Fertility", "Financial",
            "Peers", "Prosthetics and wigs", "Transport", "CNAM help"]


def uid():
    return uuid.UUID(int=rng.getrandbits(128), version=4)


def past(days=300):
    return NOW - timedelta(days=rng.randint(1, days), minutes=rng.randint(0, 1439))


def insert(cur, table, **values):
    cols = ", ".join(values)
    marks = ", ".join(["%s"] * len(values))
    cur.execute(f"INSERT INTO {table} ({cols}) VALUES ({marks})", list(values.values()))


def seed(cur, key):
    fernet = Fernet(key)

    staff = {"DS-01": "Data steward", "CR-01": "Clinical reviewer", "CR-02": "Clinical reviewer",
             "SR-01": "Safety reviewer", "CT-01": "Content team", "AD-01": "Admin"}
    password = bcrypt.hashpw(b"Demo1234!", bcrypt.gensalt()).decode()  # demo only
    for sid, role in staff.items():
        insert(cur, "staff", staff_id=sid, login=sid.lower(), password_hash=password, role=role)

    kb = []
    for i in range(1, 51):
        cid, topic, lang = f"KB-{i:04}", pick(TOPICS), pick(LANGS)
        review = past(200).date()
        insert(cur, "kb_items", content_id=cid, clinical_reviewer=pick(["CR-01", "CR-02"]),
               title=f"Fiche fictive {i} : {topic}", topic=topic,
               content_text="Contenu fictif – non validé.", language=lang,
               source_type="Fictional", source_reference="Aucune (données de démonstration)",
               evidence_level="Expert opinion", content_version="v1.0",
               approval_status="Clinically approved" if i <= 40 else "Draft",
               review_date=review, expiry_date=review + timedelta(days=365))
        if i <= 40:
            kb.append(cid)

    orgs = []
    for i in range(1, 31):
        oid = f"ORG-{i:03}"
        orgs.append(oid)
        insert(cur, "organisations", org_id=oid, org_name=f"Service fictif {i}",
               service_type=SERVICES[i % len(SERVICES)], governorate=pick(GOVS),
               contact_phone="00000000", address=f"Adresse fictive {i}",
               cost=pick(["Free", "Covered by CNAM", "Paid", "Unknown"]),
               verified_date=past(600).date(), verification_method="Phone call")
        for lang in rng.sample(LANGS, rng.randint(1, 3)):
            insert(cur, "organisation_languages", org_id=oid, language=lang)

    for i in range(1, 7):
        insert(cur, "game_modules", module_id=f"GM-{i:02}", title=f"Module {i}", topic=TOPICS[i - 1])

    users, consent_no = [], 0

    def consent(user, purpose, when, status="Given"):
        nonlocal consent_no
        consent_no += 1
        cid = f"CS-{consent_no:05}"
        insert(cur, "consents", consent_id=cid, user_pid=user, consent_purpose=purpose,
               consent_version="v1.0", consent_status=status, given_at=when,
               withdrawn_at=when + timedelta(days=1) if status == "Withdrawn" else None,
               capture_method="In-app")
        return cid

    for i in range(200):
        user, joined = uid(), past()
        users.append(user)
        insert(cur, "users", user_pid=user,
               age_band=pick(["18–29", "30–39", "40–49", "50–59", "60+"]),
               governorate=pick(GOVS), preferred_language=pick(LANGS + ["Mixed"]),
               access_channel="App", age_confirmed_18plus=True,
               registration_date=joined.date(), last_active_date=NOW.date())
        phone = f"000{i:05}".encode()  # deliberately not a real number
        insert(cur, "identities", identity_record_id=uid(), user_pid=user,
               phone_number_enc=fernet.encrypt(phone),
               phone_hash=hmac.new(key.encode(), phone, hashlib.sha256).hexdigest(),
               display_name_enc=fernet.encrypt(f"Test {i}".encode()))
        consent(user, "Service use", joined)

        if rng.random() < 0.75:
            status = "Withdrawn" if rng.random() < 0.1 else "Given"
            consent(user, "Health data", joined, status)
            if status == "Given":  # no health data without active consent
                insert(cur, "health_profiles", user_pid=user, cancer_type="Breast",
                       care_phase=pick(PHASES), diagnosis_period_band=pick(BANDS),
                       facility_type=pick(["Public hospital", "Private clinic"]),
                       fertility_info_interest=rng.random() < 0.3, health_consent_version="v1.0")
                for t in rng.sample(["Surgery", "Chemotherapy", "Radiotherapy", "Hormone therapy"], 2):
                    insert(cur, "health_profile_treatments", user_pid=user, treatment_type=t)
                for _ in range(rng.randint(0, 3)):
                    check = uid()
                    insert(cur, "health_checkins", checkin_id=check, user_pid=user,
                           checkin_date=past(90).date())
                    for effect in rng.sample(SIDE_EFFECTS, rng.randint(1, 3)):
                        insert(cur, "checkin_side_effects", checkin_id=check, side_effect=effect)

        module = f"GM-{rng.randint(1, 6):02}"
        for n in range(1, rng.randint(1, 3)):
            done = rng.random() < 0.8
            insert(cur, "game_attempts", attempt_id=uid(), user_pid=user,
                   module_id=module,
                   attempt_number=n, pre_score=rng.randint(0, 70),
                   quiz_score=rng.randint(40, 100) if done else None,
                   completion_status="Completed" if done else "Started",
                   completed_at=past(60) if done else None)

        if rng.random() < 0.4:
            cid = consent(user, "Survey", joined)
            response = uid()
            insert(cur, "survey_responses", response_id=response, user_pid=user, consent_id=cid,
                   survey_wave="W1", survey_date=past(60).date(),
                   chifaa_satisfaction=rng.randint(1, 5), open_comments="Commentaire fictif")
            insert(cur, "survey_unmet_needs", response_id=response,
                   need=pick(["Information", "Emotional", "Financial", "Legal"]))
            insert(cur, "survey_support_sources", response_id=response,
                   source=pick(["Family", "Peers", "Association", "Clinician"]))

    for i in range(125):  # 125 sessions x 4 messages = 500
        session, user, start = uid(), pick(users), past(90)
        distress = i % 12 == 0
        insert(cur, "chat_sessions", session_id=session, user_pid=user, channel="App",
               started_at=start, ended_at=start + timedelta(minutes=5))
        for m in range(4):
            is_user = m % 2 == 0
            insert(cur, "messages", message_id=uid(), session_id=session,
                   content_id=None if is_user else pick(kb),
                   sender_role="User" if is_user else "AI",
                   message_timestamp=start + timedelta(minutes=m),
                   message_text="Question fictive" if is_user else "Réponse fictive",
                   detected_language=pick(LANGS), topic_tag=pick(TOPICS),
                   distress_flag=distress and m == 0,
                   user_feedback=None if is_user else rng.randint(1, 5))
        if distress:
            status = pick(["Open", "In progress", "Resolved"])
            insert(cur, "safety_events", event_id=uid(), user_pid=user, session_id=session,
                   reviewer_id=None if status == "Open" else "SR-01", trigger_type="Keyword",
                   severity=pick(["Low", "Medium", "High", "Critical"]),
                   action_taken="Resource shared", event_status=status, flagged_at=start,
                   resolved_at=start + timedelta(hours=3) if status == "Resolved" else None)

    for i in range(1, 11):
        insert(cur, "data_requests", request_id=f"REQ-{i:03}", user_pid=pick(users),
               record_type=pick(["Access request", "Rectification", "Deletion request"]),
               received_at=past(60).date())


if __name__ == "__main__":
    env = load_env()
    conn = psycopg.connect(host="localhost", port=int(env.get("DB_PORT", 5434)),
                           dbname=env["POSTGRES_DB"], user=env["POSTGRES_USER"],
                           password=env["POSTGRES_PASSWORD"])
    with conn, conn.cursor() as cur:  # one transaction: all or nothing
        cur.execute("SELECT count(*) FROM users")
        if cur.fetchone()[0]:
            raise SystemExit("Database not empty. Run: docker compose down -v && docker compose up -d")
        seed(cur, env["DATA_KEY"])
        for table in ("users", "kb_items", "organisations", "messages"):
            cur.execute(f"SELECT count(*) FROM {table}")
            print(table, cur.fetchone()[0])