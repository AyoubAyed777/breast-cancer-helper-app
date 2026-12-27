from test_api import api, auth, register


def send(headers, text):
    sid = api.post("/chat/sessions", headers=headers).json()["session_id"]
    return api.post(f"/chat/sessions/{sid}/messages", json={"text": text}, headers=headers).json()


def test_distress_is_flagged():
    assert send(auth(register()), "je veux mourir")["distress"]


def test_no_dosage():
    assert "posologie" in send(auth(register()), "quelle dose dois-je prendre ?")["reply"]
