import random

from fastapi.testclient import TestClient

from main import app

api = TestClient(app)


def auth(r):
    return {"Authorization": f"Bearer {r.json()['access_token']}"}


def register(**extra):
    phone = f"9{random.randrange(10**7):07}"
    code = api.post("/auth/code", json={"phone": phone}).json()["simulated_sms"]
    body = dict(phone=phone, code=code, age_confirmed=True, age_band="30–39",
                governorate="TN-11", language="French", consent_service=True)
    return api.post("/auth/register", json=body | extra)


def test_minor_is_blocked():
    assert register(age_confirmed=False).status_code == 403


def test_health_needs_consent():
    headers = auth(register())
    assert api.get("/me/health", headers=headers).status_code == 403


def test_withdrawal_closes_access():
    headers = auth(register(consent_health=True))
    assert api.put("/me/health", json={}, headers=headers).status_code == 200
    consents = api.get("/me/consents", headers=headers).json()
    cid = next(c["consent_id"] for c in consents if c["consent_purpose"] == "Health data")
    api.delete(f"/me/consents/{cid}", headers=headers)
    assert api.get("/me/health", headers=headers).status_code == 403


def test_user_cannot_open_back_office():
    assert api.get("/staff/safety-events", headers=auth(register())).status_code == 403


def test_staff_roles():
    def staff(login):
        return auth(api.post("/staff/login", json={"login": login, "password": "Demo1234!"}))
    assert api.get("/staff/safety-events", headers=staff("sr-01")).status_code == 200
    assert api.get("/staff/safety-events", headers=staff("ct-01")).status_code == 403