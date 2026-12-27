from test_api import api, auth, register


def test_export_and_deletion():
    headers = auth(register())
    export = api.get("/me/export", headers=headers).json()
    assert "health_profile" not in export
    first = api.post("/me/deletion-request", headers=headers).json()
    assert api.post("/me/deletion-request", headers=headers).json() == first
