from typing import Literal

from fastapi import APIRouter, Depends, HTTPException
from pydantic import BaseModel, Field

from main import db, require_role

router = APIRouter(prefix="/staff")
content_staff = require_role("Content team", "Clinical reviewer")
reviewer = require_role("Clinical reviewer")
safety = require_role("Safety reviewer")
directory = require_role("Content team")


def one(cursor):
    row = cursor.fetchone()
    if not row:
        raise HTTPException(404, "Not found or not allowed in this state")
    return row


# ---------- B2 content ----------
class Sheet(BaseModel):
    title: str = Field(min_length=3, max_length=200)
    topic: str = Field(min_length=2, max_length=50)
    content_text: str = Field(min_length=3)
    language: Literal["Darija", "French", "MSA"]
    replaces: str | None = None


@router.get("/content")
def sheets(_=Depends(content_staff), conn=Depends(db)):
    return conn.execute("SELECT content_id, title, content_version, approval_status, content_text "
                        "FROM kb_items ORDER BY approval_status <> 'Draft', content_id DESC").fetchall()


@router.post("/content", status_code=201)
def draft(s: Sheet, _=Depends(content_staff), conn=Depends(db)):
    conn.execute("SELECT pg_advisory_xact_lock(3)")
    version = "v1.0"
    if s.replaces:  # a modified sheet is a new version, the old row is never edited
        old = one(conn.execute("SELECT content_version FROM kb_items WHERE content_id=%s", [s.replaces]))
        version = f"v{int(old['content_version'][1:].split('.')[0]) + 1}.0"
    n = conn.execute("SELECT coalesce(max(substr(content_id, 4)::int), 0) + 1 AS n FROM kb_items").fetchone()["n"]
    ref = f"Remplace {s.replaces}" if s.replaces else "Démonstration"
    conn.execute("""INSERT INTO kb_items (content_id, title, topic, content_text, language, source_type,
                    source_reference, content_version) VALUES (%s,%s,%s,%s,%s,'Fictional',%s,%s)""",
                 [f"KB-{n:04}", s.title, s.topic, s.content_text, s.language, ref, version])
    conn.commit()
    return {"content_id": f"KB-{n:04}"}


@router.post("/content/{content_id}/approve")
def approve(content_id: str, staff=Depends(reviewer), conn=Depends(db)):
    row = one(conn.execute("""UPDATE kb_items SET approval_status='Clinically approved', clinical_reviewer=%s,
        review_date=CURRENT_DATE, expiry_date=CURRENT_DATE + 365
        WHERE content_id=%s AND approval_status='Draft' RETURNING source_reference""", [staff, content_id]))
    if row["source_reference"].startswith("Remplace "):
        conn.execute("UPDATE kb_items SET approval_status='Retired', superseded_by=%s WHERE content_id=%s",
                     [content_id, row["source_reference"].split()[1]])
    conn.commit()
    return {"status": "Clinically approved"}


@router.post("/content/{content_id}/retire")
def retire(content_id: str, _=Depends(reviewer), conn=Depends(db)):
    one(conn.execute("UPDATE kb_items SET approval_status='Retired' WHERE content_id=%s RETURNING 1", [content_id]))
    conn.commit()
    return {"status": "Retired"}


# ---------- B3 safety queue (listing is GET /staff/safety-events) ----------
class Follow(BaseModel):
    event_status: Literal["Open", "In progress", "Resolved", "Closed"]
    action_taken: Literal["Resource shared", "Human contacted", "Referral", "None needed"]


@router.put("/safety-events/{event_id}")
def follow(event_id: str, f: Follow, staff=Depends(safety), conn=Depends(db)):
    one(conn.execute("""UPDATE safety_events SET event_status=%(s)s::varchar, action_taken=%(a)s, reviewer_id=%(r)s,
        resolved_at = CASE WHEN %(s)s::varchar IN ('Resolved','Closed') THEN coalesce(resolved_at, now()) END
        WHERE event_id::text=%(id)s RETURNING 1""",
                     {"s": f.event_status, "a": f.action_taken, "r": staff, "id": event_id}))
    conn.execute("""INSERT INTO access_log (staff_id, table_name, record_ref, action, purpose)
                    VALUES (%s, 'safety_events', %s, 'Edit', 'Safety follow-up')""", [staff, event_id])
    conn.commit()
    return {"saved": True}


# ---------- B4 directory ----------
class Org(BaseModel):
    org_name: str = Field(min_length=2, max_length=200)
    service_type: str = Field(max_length=30)
    governorate: str = Field(pattern=r"^TN-\d{2}$")
    contact_phone: str = Field("", max_length=20)
    address: str = ""


@router.get("/organisations")
def orgs(_=Depends(directory), conn=Depends(db)):
    return conn.execute("""SELECT *, verified_date < CURRENT_DATE - INTERVAL '12 months' AS outdated
                           FROM organisations ORDER BY outdated DESC, org_name""").fetchall()


@router.post("/organisations", status_code=201)
def add_org(o: Org, _=Depends(directory), conn=Depends(db)):
    conn.execute("SELECT pg_advisory_xact_lock(4)")
    n = conn.execute("SELECT coalesce(max(substr(org_id, 5)::int), 0) + 1 AS n FROM organisations").fetchone()["n"]
    conn.execute("""INSERT INTO organisations (org_id, org_name, service_type, governorate, contact_phone,
                    address, verified_date) VALUES (%s,%s,%s,%s,%s,%s,CURRENT_DATE)""",
                 [f"ORG-{n:03}", o.org_name, o.service_type, o.governorate, o.contact_phone, o.address])
    conn.commit()
    return {"org_id": f"ORG-{n:03}"}


@router.put("/organisations/{org_id}")
def edit_org(org_id: str, o: Org, _=Depends(directory), conn=Depends(db)):
    one(conn.execute("""UPDATE organisations SET org_name=%s, service_type=%s, governorate=%s,
        contact_phone=%s, address=%s, verified_date=CURRENT_DATE, verification_method='Phone call'
        WHERE org_id=%s RETURNING 1""",
                     [o.org_name, o.service_type, o.governorate, o.contact_phone, o.address, org_id]))
    conn.commit()
    return {"saved": True}
