from fastapi import APIRouter, Depends

from main import current_user, db, fernet

router = APIRouter(prefix="/me")


@router.get("/export")
def export(user=Depends(current_user), conn=Depends(db)):
    def rows(sql):
        return conn.execute(sql, [user]).fetchall()

    identity = rows("SELECT phone_number_enc, display_name_enc FROM identities WHERE user_pid=%s")[0]
    data = {
        "phone": fernet.decrypt(bytes(identity["phone_number_enc"])).decode(),
        "profile": rows("SELECT * FROM users WHERE user_pid=%s"),
        "consents": rows("SELECT * FROM consents WHERE user_pid=%s"),
        "messages": rows("""SELECT m.* FROM messages m JOIN chat_sessions s USING (session_id)
                            WHERE s.user_pid=%s ORDER BY message_timestamp"""),
        "safety_events": rows("SELECT * FROM safety_events WHERE user_pid=%s"),
        "game_attempts": rows("SELECT * FROM game_attempts WHERE user_pid=%s"),
        "survey_responses": rows("""SELECT r.*,
            ARRAY(SELECT need FROM survey_unmet_needs n WHERE n.response_id=r.response_id) AS unmet_needs,
            ARRAY(SELECT source FROM survey_support_sources x WHERE x.response_id=r.response_id) AS support_sources
            FROM survey_responses r WHERE user_pid=%s"""),
        "data_requests": rows("SELECT * FROM data_requests WHERE user_pid=%s"),
    }
    # project rule: health tables are never read without an active health consent
    if rows("""SELECT 1 FROM consents WHERE user_pid=%s AND consent_purpose='Health data'
               AND consent_status='Given'"""):
        data["health_profile"] = rows("SELECT * FROM health_profiles WHERE user_pid=%s")
        data["treatments"] = rows("SELECT treatment_type FROM health_profile_treatments WHERE user_pid=%s")
        data["checkins"] = rows("""SELECT c.checkin_date, e.side_effect FROM health_checkins c
                                   JOIN checkin_side_effects e USING (checkin_id) WHERE c.user_pid=%s""")
    else:
        data["health"] = "Not included: health consent is not active"
    return data


@router.post("/deletion-request", status_code=201)
def ask_deletion(user=Depends(current_user), conn=Depends(db)):
    conn.execute("SELECT pg_advisory_xact_lock(2)")
    open_one = conn.execute("""SELECT request_id FROM data_requests WHERE user_pid=%s
                               AND record_type='Deletion request' AND closed_at IS NULL""", [user]).fetchone()
    if open_one:
        return open_one
    n = conn.execute("SELECT coalesce(max(substr(request_id, 5)::int), 0) + 1 AS n FROM data_requests").fetchone()["n"]
    rid = f"REQ-{n:03}"
    conn.execute("""INSERT INTO data_requests (request_id, user_pid, record_type, received_at)
                    VALUES (%s, %s, 'Deletion request', CURRENT_DATE)""", [rid, user])
    conn.commit()
    return {"request_id": rid}
