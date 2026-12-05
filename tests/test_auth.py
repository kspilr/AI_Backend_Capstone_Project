def test_register_creates_user_and_returns_token(client):
    resp = client.post(
        "/api/auth/register",
        json={"name": "Alice", "email": "alice@example.com", "password": "Secret@123"},
    )
    assert resp.status_code == 201
    body = resp.json()
    assert body["user"]["email"] == "alice@example.com"
    assert body["access_token"]


def test_register_duplicate_email_fails(client):
    payload = {"name": "Bob", "email": "bob@example.com", "password": "Secret@123"}
    client.post("/api/auth/register", json=payload)
    resp = client.post("/api/auth/register", json=payload)
    assert resp.status_code == 400


def test_login_success(client):
    client.post(
        "/api/auth/register",
        json={"name": "Carol", "email": "carol@example.com", "password": "Secret@123"},
    )
    resp = client.post(
        "/api/auth/login", json={"email": "carol@example.com", "password": "Secret@123"}
    )
    assert resp.status_code == 200
    assert resp.json()["access_token"]


def test_login_wrong_password_fails(client):
    client.post(
        "/api/auth/register",
        json={"name": "Dave", "email": "dave@example.com", "password": "Secret@123"},
    )
    resp = client.post(
        "/api/auth/login", json={"email": "dave@example.com", "password": "WrongPass"}
    )
    assert resp.status_code == 401


def test_me_requires_auth(client):
    resp = client.get("/api/auth/me")
    assert resp.status_code == 401


def test_me_returns_current_user(client, auth_headers):
    resp = client.get("/api/auth/me", headers=auth_headers)
    assert resp.status_code == 200
    assert "@example.com" in resp.json()["email"]
