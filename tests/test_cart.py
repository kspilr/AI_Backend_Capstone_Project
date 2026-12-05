def _first_book_id(client):
    return client.get("/api/books").json()["items"][0]["id"]


def test_cart_starts_empty(client, auth_headers):
    resp = client.get("/api/cart", headers=auth_headers)
    assert resp.status_code == 200
    assert resp.json()["items"] == []


def test_add_to_cart(client, auth_headers):
    book_id = _first_book_id(client)
    resp = client.post("/api/cart", json={"book_id": book_id, "quantity": 2}, headers=auth_headers)
    assert resp.status_code == 201
    body = resp.json()
    assert len(body["items"]) == 1
    assert body["items"][0]["quantity"] == 2


def test_add_to_cart_requires_auth(client):
    book_id = _first_book_id(client)
    resp = client.post("/api/cart", json={"book_id": book_id, "quantity": 1})
    assert resp.status_code == 401


def test_update_cart_item_quantity(client, auth_headers):
    book_id = _first_book_id(client)
    client.post("/api/cart", json={"book_id": book_id, "quantity": 1}, headers=auth_headers)
    item_id = client.get("/api/cart", headers=auth_headers).json()["items"][0]["id"]

    resp = client.put(f"/api/cart/{item_id}", json={"quantity": 5}, headers=auth_headers)
    assert resp.status_code == 200
    assert resp.json()["items"][0]["quantity"] == 5


def test_update_cart_item_to_zero_removes_it(client, auth_headers):
    book_id = _first_book_id(client)
    client.post("/api/cart", json={"book_id": book_id, "quantity": 1}, headers=auth_headers)
    item_id = client.get("/api/cart", headers=auth_headers).json()["items"][0]["id"]

    resp = client.put(f"/api/cart/{item_id}", json={"quantity": 0}, headers=auth_headers)
    assert resp.status_code == 200
    assert resp.json()["items"] == []


def test_remove_cart_item(client, auth_headers):
    book_id = _first_book_id(client)
    client.post("/api/cart", json={"book_id": book_id, "quantity": 1}, headers=auth_headers)
    item_id = client.get("/api/cart", headers=auth_headers).json()["items"][0]["id"]

    resp = client.delete(f"/api/cart/{item_id}", headers=auth_headers)
    assert resp.status_code == 200
    assert resp.json()["items"] == []
