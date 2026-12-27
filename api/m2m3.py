from datetime import date
from typing import Literal

from fastapi import APIRouter, Depends
from pydantic import BaseModel, Field

from main import current_user, db, health_version

router = APIRouter(prefix="/me")
Treatment = Literal["Surgery", "Reconstruction", "Chemotherapy", "Radiotherapy", "Hormone therapy",
                    "Targeted therapy", "Immunotherapy", "Prefer not to say"]
Effect = Literal["Fatigue", "Nausea", "Pain", "Hair loss", "Insomnia", "Anxiety"]  # TODO AT-073


class Profile(BaseModel):
    age_band: Literal["18–29", "30–39", "40–49", "50–59", "60+"]
    governorate: str = Field(pattern=r"^TN-\d{2}$")
    preferred_language: Literal["Darija", "French", "MSA", "Mixed"]


@router.get("/profile")
def get_profile(user=Depends(current_user), conn=Depends(db)):
    return conn.execute("SELECT age_band, governorate, preferred_language FROM users WHERE user_pid = %s",
                        [user]).fetchone()


@router.put("/profile")
def put_profile(p: Profile, user=Depends(current_user), conn=Depends(db)):
    conn.execute("UPDATE users SET age_band=%s, governorate=%s, preferred_language=%s WHERE user_pid=%s",
                 [p.age_band, p.governorate, p.preferred_language, user])
    conn.commit()
    return {"saved": True}


class Journey(BaseModel):
    cancer_type: Literal["Breast", "Cervical", "Other", "Prefer not to say"]
    care_phase: Literal["Diagnosis", "Treatment", "Follow-up", "Survivorship", "Prefer not to say"]  # TODO AT-007
    diagnosis_period_band: Literal["<1 yr", "1–2 yrs", "3–5 yrs", ">5 yrs"] | None = None
    diagnosis_year: int | None = Field(None, ge=1950, le=date.today().year)
    facility_type: Literal["Public hospital", "Private clinic", "Abroad", "Prefer not to say"]
    fertility_info_interest: bool | None = None
    treatments: list[Treatment] = []


@router.get("/journey")
def get_journey(_=Depends(health_version), user=Depends(current_user), conn=Depends(db)):
    row = conn.execute("SELECT * FROM health_profiles WHERE user_pid=%s", [user]).fetchone()
    if not row:
        return {}
    rows = conn.execute("SELECT treatment_type FROM health_profile_treatments WHERE user_pid=%s", [user])
    return row | {"treatments": [r["treatment_type"] for r in rows]}


@router.put("/journey")
def put_journey(j: Journey, version=Depends(health_version), user=Depends(current_user), conn=Depends(db)):
    data = j.model_dump(exclude={"treatments"}) | {"health_consent_version": version}
    cols = ", ".join(data)
    marks = ", ".join(["%s"] * len(data))
    sets = ", ".join(f"{c}=EXCLUDED.{c}" for c in data)
    conn.execute(f"INSERT INTO health_profiles (user_pid, {cols}) VALUES (%s, {marks}) "
                 f"ON CONFLICT (user_pid) DO UPDATE SET {sets}, updated_at=now()", [user, *data.values()])
    conn.execute("DELETE FROM health_profile_treatments WHERE user_pid=%s", [user])
    for t in set(j.treatments):
        conn.execute("INSERT INTO health_profile_treatments VALUES (%s, %s)", [user, t])
    conn.commit()
    return {"saved": True}


class Checkin(BaseModel):
    side_effects: list[Effect] = Field(min_length=1)


@router.get("/checkins")
def get_checkins(_=Depends(health_version), user=Depends(current_user), conn=Depends(db)):
    return conn.execute(
        """SELECT c.checkin_date, array_agg(e.side_effect) AS side_effects
           FROM health_checkins c JOIN checkin_side_effects e USING (checkin_id)
           WHERE c.user_pid=%s GROUP BY c.checkin_id ORDER BY c.checkin_date DESC""", [user]).fetchall()


@router.post("/checkins", status_code=201)
def add_checkin(c: Checkin, _=Depends(health_version), user=Depends(current_user), conn=Depends(db)):
    cid = conn.execute("INSERT INTO health_checkins (user_pid, checkin_date) VALUES (%s, CURRENT_DATE) "
                       "RETURNING checkin_id", [user]).fetchone()["checkin_id"]
    for e in set(c.side_effects):
        conn.execute("INSERT INTO checkin_side_effects VALUES (%s, %s)", [cid, e])
    conn.commit()
    return {"saved": True}
