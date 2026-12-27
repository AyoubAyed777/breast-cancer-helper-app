from typing import Literal

from fastapi import APIRouter, Depends, HTTPException
from pydantic import BaseModel, Field

from main import current_user, db, require_role

router = APIRouter()
steward = require_role("Data steward", "Admin")
# Fictional demo questions: (question, choices, correct index, explanation)
QUIZ = [("[Fictif] Qui peut poser un diagnostic ?", ["L’application", "Un médecin"], 1,
         "L’application ne pose aucun diagnostic."),
        ("[Fictif] En cas de détresse, que faire ?", ["Contacter une personne", "Rester seule"], 0,
         "Il faut parler à un proche ou à un professionnel.")]


@router.get("/game")
def modules(user=Depends(current_user), conn=Depends(db)):
    return conn.execute("""SELECT m.module_id, m.title, m.topic, count(a.attempt_id) AS attempts,
        max(a.quiz_score) AS best FROM game_modules m LEFT JOIN game_attempts a
        ON a.module_id=m.module_id AND a.user_pid=%s WHERE m.active GROUP BY m.module_id
        ORDER BY m.module_id""", [user]).fetchall()


@router.get("/game/questions")
def questions(_=Depends(current_user)):
    return [{"question": q, "choices": c} for q, c, _a, _e in QUIZ]


class Attempt(BaseModel):
    before: list[int]
    after: list[int]


@router.post("/game/{module_id}")
def attempt(module_id: str, a: Attempt, user=Depends(current_user), conn=Depends(db)):
    if len(a.before) != len(QUIZ) or len(a.after) != len(QUIZ):
        raise HTTPException(422, "Answer every question")
    if not conn.execute("SELECT 1 FROM game_modules WHERE module_id=%s AND active", [module_id]).fetchone():
        raise HTTPException(404, "Unknown module")

    def score(answers):
        return round(100 * sum(x == q[2] for x, q in zip(answers, QUIZ)) / len(QUIZ))

    conn.execute("SELECT pg_advisory_xact_lock(5)")
    conn.execute("""INSERT INTO game_attempts (user_pid, module_id, attempt_number, pre_score, quiz_score,
        completion_status, completed_at) SELECT %s, %s, coalesce(max(attempt_number),0)+1, %s, %s,
        'Completed', now() FROM game_attempts WHERE user_pid=%s AND module_id=%s""",
                 [user, module_id, score(a.before), score(a.after), user, module_id])
    conn.commit()
    return {"before": score(a.before), "after": score(a.after),
            "errors": [f"{q[0]} {q[3]}" for x, q in zip(a.after, QUIZ) if x != q[2]]}


class Survey(BaseModel):
    need: Literal["Information", "Emotional", "Financial", "Legal", "Fertility", "Practical", "Other"]
    source: Literal["Family", "Peers", "Association", "Clinician", "Online", "CHIFAA"]
    satisfaction: int = Field(ge=1, le=5)
    comment: str = Field("", max_length=500)


@router.post("/survey", status_code=201)
def survey(s: Survey, user=Depends(current_user), conn=Depends(db)):
    consent = conn.execute("""SELECT consent_id FROM consents WHERE user_pid=%s AND consent_purpose='Survey'
        AND consent_status='Given' LIMIT 1""", [user]).fetchone()
    if not consent:
        raise HTTPException(403, "Survey consent required")
    rid = conn.execute("""INSERT INTO survey_responses (user_pid, consent_id, survey_wave, survey_date,
        chifaa_satisfaction, open_comments) VALUES (%s,%s,'W1',CURRENT_DATE,%s,%s) RETURNING response_id""",
                       [user, consent["consent_id"], s.satisfaction, s.comment]).fetchone()["response_id"]
    conn.execute("INSERT INTO survey_unmet_needs VALUES (%s,%s)", [rid, s.need])
    conn.execute("INSERT INTO survey_support_sources VALUES (%s,%s)", [rid, s.source])
    conn.commit()
    return {"saved": True}


def log(conn, staff, table, ref, action):
    conn.execute("""INSERT INTO access_log (staff_id, table_name, record_ref, action, purpose)
                    VALUES (%s,%s,%s,%s,'Support')""", [staff, table, ref, action])


@router.get("/staff/requests")
def requests(staff=Depends(steward), conn=Depends(db)):
    rows = conn.execute("SELECT * FROM data_requests ORDER BY closed_at IS NOT NULL, received_at").fetchall()
    log(conn, staff, "data_requests", "list", "Read")
    conn.commit()
    return rows


@router.post("/staff/requests/{request_id}/close")
def close(request_id: str, staff=Depends(steward), conn=Depends(db)):
    r = conn.execute("SELECT * FROM data_requests WHERE request_id=%s AND closed_at IS NULL FOR UPDATE",
                     [request_id]).fetchone()
    if not r:
        raise HTTPException(404, "No open request")
    deletion = r["record_type"] == "Deletion request"
    if deletion and r["user_pid"]:  # cascades personal data, keeps consents and requests as proof
        conn.execute("DELETE FROM users WHERE user_pid=%s", [r["user_pid"]])
    conn.execute("UPDATE data_requests SET closed_at=CURRENT_DATE, handled_by=%s, outcome=%s WHERE request_id=%s",
                 [staff, "Account deleted" if deletion else "Processed", request_id])
    log(conn, staff, "data_requests", request_id, "Delete" if deletion else "Edit")
    conn.commit()
    return {"closed": True}


@router.get("/staff/access-log")
def access_log(_=Depends(steward), conn=Depends(db)):
    return conn.execute("SELECT * FROM access_log ORDER BY accessed_at DESC LIMIT 50").fetchall()


@router.get("/staff/dashboard")
def dashboard(_=Depends(steward), conn=Depends(db)):
    def rows(sql):  # every query returns label, value, people
        return [{"label": r["label"], "value": str(r["value"]) if r["people"] >= 5 else "< 5 pers."}
                for r in conn.execute(sql).fetchall()]

    return (rows("""SELECT 'Actives (30 j)' AS label, count(*) AS value, count(*) AS people FROM users
                    WHERE last_active_date >= CURRENT_DATE - 30""")
            + rows("""SELECT m.topic_tag AS label, count(*) AS value, count(DISTINCT s.user_pid) AS people
                      FROM messages m JOIN chat_sessions s USING (session_id)
                      WHERE m.sender_role='User' AND m.topic_tag IS NOT NULL
                      GROUP BY m.topic_tag ORDER BY value DESC LIMIT 5""")
            + rows("""SELECT 'Note moyenne' AS label, round(avg(m.user_feedback), 2) AS value,
                      count(DISTINCT s.user_pid) AS people FROM messages m JOIN chat_sessions s USING (session_id)
                      WHERE m.user_feedback IS NOT NULL""")
            + rows("""SELECT event_status AS label, count(*) AS value, count(DISTINCT user_pid) AS people
                      FROM safety_events GROUP BY event_status"""))
