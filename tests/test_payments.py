def _place_order(client, auth_headers):
    book_id = client.get("/api/books").json()["items"][0]["id"]
    client.post("/api/cart", json={"book_id": book_id, "quantity": 1}, headers=auth_headers)
    address = client.post(
        "/api/addresses",
        json={
            "first_name": "Test",
            "last_name": "User",
            "line1": "123 Main St",
            "city": "Mumbai",
            "state": "MH",
            "pin": "400001",
            "phone": "9999999999",
        },
        headers=auth_headers,
    ).json()
    return client.post(
        "/api/orders",
        json={"address_id": address["id"], "gift_points_to_redeem": 0},
        headers=auth_headers,
    ).json()


def test_initiate_payment_success(client, auth_headers):
    order = _place_order(client, auth_headers)
    resp = client.post(
        f"/api/payments/{order['id']}/initiate", json={"method": "credit_card"}, headers=auth_headers
    )
    assert resp.status_code == 201
    body = resp.json()
    assert body["status"] == "SUCCESS"
    assert body["transaction_ref"]


def test_initiate_payment_invalid_method(client, auth_headers):
    order = _place_order(client, auth_headers)
    resp = client.post(
        f"/api/payments/{order['id']}/initiate", json={"method": "bitcoin"}, headers=auth_headers
    )
    assert resp.status_code == 400


def test_payment_status_after_payment(client, auth_headers):
    order = _place_order(client, auth_headers)
    client.post(f"/api/payments/{order['id']}/initiate", json={"method": "upi"}, headers=auth_headers)
    resp = client.get(f"/api/payments/{order['id']}/status", headers=auth_headers)
    assert resp.status_code == 200
    assert resp.json()["status"] == "SUCCESS"


def test_order_status_confirmed_after_payment(client, auth_headers):
    order = _place_order(client, auth_headers)
    client.post(f"/api/payments/{order['id']}/initiate", json={"method": "wallet"}, headers=auth_headers)
    resp = client.get(f"/api/orders/{order['id']}", headers=auth_headers)
    assert resp.json()["status"] == "CONFIRMED"
