import re
import time
import unicodedata
from pathlib import Path
from uuid import UUID

from fastapi import APIRouter, Depends, HTTPException
from pydantic import BaseModel, Field

from main import current_user, db

router = APIRouter(prefix="/chat")


def norm(text):
    text = unicodedata.normalize("NFKD", text.lower())
    return "".join(c for c in text if not unicodedata.combining(c))


KEYWORDS = [norm(line.strip()) for line in
            (Path(__file__).parent / "distress_keywords.txt").read_text(encoding="utf-8").splitlines()
            if line.strip() and not line.startswith("#")]
# questions asking for a diagnosis or a dosage
MEDICAL = re.compile(r"dose|posologie|combien de (mg|comprim)|diagnosti|est.ce que j.ai|جرعة|تشخيص|قداش من دواء")
# fixed replies. Help resources must come from the CHIFAA team: never invent numbers.
REPLIES = {
    "distress": ("Vous n’êtes pas seule. Parlez maintenant à un proche ou à un professionnel. "
                 "[Ressources CHIFAA à fournir]", "لست وحدك. تحدثي الآن مع شخص قريب أو مختص. [موارد شفاء]"),
    "medical": ("Je ne peux pas donner de diagnostic ni de posologie. Demandez à votre équipe soignante.",
                "لا يمكنني تقديم تشخيص أو جرعة. اسألي الفريق الطبي."),
    "none": ("Je n’ai pas trouvé de fiche validée. Consultez l’annuaire des services.",
             "لم أجد مقالا معتمدا. راجعي دليل الخدمات."),
}


class Text(BaseModel):
    text: str = Field(min_length=1, max_length=1000)


@router.post("/sessions", status_code=201)
def start(user=Depends(current_user), conn=Depends(db)):
    row = conn.execute("INSERT INTO chat_sessions (user_pid, channel, started_at) "
                       "VALUES (%s, 'App', now()) RETURNING session_id", [user]).fetchone()
    conn.commit()
    return row


@router.post("/sessions/{session_id}/messages")
def send(session_id: UUID, body: Text, user=Depends(current_user), conn=Depends(db)):
    began = time.monotonic()
    if not conn.execute("SELECT 1 FROM chat_sessions WHERE session_id=%s AND user_pid=%s",
                        [session_id, user]).fetchone():
        raise HTTPException(404, "Unknown session")
    text = norm(body.text)
    arabic = bool(re.search(r"[\u0600-\u06FF]", body.text))
    # rough heuristic: Latin letters mixed with digits such as 3, 7, 9 means Darija
    language = "MSA" if arabic else "Darija" if re.search(r"[a-z][379]|[379][a-z]", text) else "French"
    distress = any(k in text for k in KEYWORDS)
    sheet = None
    if not distress and not MEDICAL.search(text):
        words = [f"%{w}%" for w in re.findall(r"\w{4,}", body.text.lower())]
        if words:
            sheet = conn.execute(
                """SELECT content_id, title, topic, content_text FROM kb_items
                   WHERE approval_status='Clinically approved' AND (expiry_date IS NULL OR expiry_date >= CURRENT_DATE)
                   AND (title ILIKE ANY(%s) OR topic ILIKE ANY(%s) OR content_text ILIKE ANY(%s))
                   ORDER BY (title ILIKE ANY(%s)) DESC, (topic ILIKE ANY(%s)) DESC LIMIT 1""",
                [words] * 5).fetchone()
    if sheet:
        reply = f"{sheet['title']}\n{sheet['content_text']}"
    else:
        kind = "distress" if distress else "medical" if MEDICAL.search(text) else "none"
        reply = REPLIES[kind][1 if arabic else 0]
    conn.execute("""INSERT INTO messages (session_id, sender_role, message_timestamp, message_text,
                    detected_language, topic_tag, distress_flag)
                    VALUES (%s, 'User', clock_timestamp(), %s, %s, %s, %s)""",
                 [session_id, body.text, language, sheet and sheet["topic"], distress])
    mid = conn.execute(
        """INSERT INTO messages (session_id, content_id, sender_role, message_timestamp, message_text,
           topic_tag, response_latency_ms) VALUES (%s, %s, 'AI', clock_timestamp(), %s, %s, %s)
           RETURNING message_id""",
        [session_id, sheet and sheet["content_id"], reply, sheet and sheet["topic"],
         int((time.monotonic() - began) * 1000)]).fetchone()["message_id"]
    if distress:
        conn.execute("""INSERT INTO safety_events (user_pid, session_id, trigger_type, severity,
                        action_taken, flagged_at) VALUES (%s, %s, 'Keyword', 'High', 'Resource shared', now())""",
                     [user, session_id])
    conn.commit()
    return {"message_id": mid, "reply": reply, "distress": distress}


@router.put("/messages/{message_id}/rating/{score}")
def rate(message_id: UUID, score: int, user=Depends(current_user), conn=Depends(db)):
    if not 1 <= score <= 5:
        raise HTTPException(422, "Score 1 to 5")
    done = conn.execute(
        """UPDATE messages m SET user_feedback=%s FROM chat_sessions s WHERE m.message_id=%s
           AND m.session_id=s.session_id AND s.user_pid=%s AND m.sender_role='AI'""",
        [score, message_id, user]).rowcount
    if not done:
        raise HTTPException(404, "Not found")
    conn.commit()
    return {"saved": True}


@router.get("/history")
def history(user=Depends(current_user), conn=Depends(db)):
    return conn.execute(
        """SELECT m.sender_role, m.message_text, m.message_timestamp FROM messages m
           JOIN chat_sessions s USING (session_id) WHERE s.user_pid=%s
           ORDER BY m.message_timestamp DESC LIMIT 40""", [user]).fetchall()
