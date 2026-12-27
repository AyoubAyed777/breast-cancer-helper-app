from fastapi import APIRouter, Depends

from main import current_user, db

router = APIRouter(dependencies=[Depends(current_user)])


@router.get("/content")
def content(conn=Depends(db)):
    # only clinically approved and not expired sheets are ever sent
    return conn.execute(
        """SELECT content_id, title, topic, language, content_text, source_reference,
                  review_date, evidence_level, is_fictional
           FROM kb_items WHERE approval_status = 'Clinically approved'
           AND (expiry_date IS NULL OR expiry_date >= CURRENT_DATE) ORDER BY topic, title""").fetchall()


@router.get("/organisations")
def organisations(conn=Depends(db)):
    return conn.execute(
        """SELECT o.org_id, o.org_name, o.service_type, o.governorate, o.address, o.contact_phone,
                  o.cost, o.verified_date, string_agg(l.language, ', ') AS languages
           FROM organisations o LEFT JOIN organisation_languages l USING (org_id)
           GROUP BY o.org_id ORDER BY o.org_name""").fetchall()
