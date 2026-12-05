from datetime import datetime, timedelta, timezone

import app.database as database_module
from app.models.order import Order
from app.models.user import User


def _first_book_id(client):
    return client.get("/api/books").json()["items"][0]["id"]


def _grant_gift_points(client, auth_headers, points):
    user_id = client.get("/api/auth/me", headers=auth_headers).json()["id"]
    db = database_module.SessionLocal()
    try:
        user = db.get(User, user_id)
        user.gift_points = points
        db.commit()
    finally:
        db.close()


def _create_address(client, auth_headers):
    resp = client.post(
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
    )
    assert resp.status_code == 201
    return resp.json()["id"]


def _checkout(client, auth_headers, gift_points=0):
    book_id = _first_book_id(client)
    client.post("/api/cart", json={"book_id": book_id, "quantity": 2}, headers=auth_headers)
    address_id = _create_address(client, auth_headers)
    resp = client.post(
        "/api/orders",
        json={"address_id": address_id, "gift_points_to_redeem": gift_points},
        headers=auth_headers,
    )
    return resp


def test_checkout_creates_order_and_clears_cart(client, auth_headers):
    resp = _checkout(client, auth_headers)
    assert resp.status_code == 201
    order = resp.json()
    assert order["status"] == "PLACED"
    assert len(order["items"]) == 1
    assert order["grand_total"] > 0

    cart = client.get("/api/cart", headers=auth_headers).json()
    assert cart["items"] == []


def test_checkout_fails_on_empty_cart(client, auth_headers):
    address_id = _create_address(client, auth_headers)
    resp = client.post(
        "/api/orders", json={"address_id": address_id, "gift_points_to_redeem": 0}, headers=auth_headers
    )
    assert resp.status_code == 400


def test_checkout_applies_gift_points_discount(client, auth_headers):
    _grant_gift_points(client, auth_headers, 10)
    resp = _checkout(client, auth_headers, gift_points=10)
    assert resp.status_code == 201
    order = resp.json()
    assert order["gift_points_redeemed"] == 10
    assert order["discount"] >= 10


def test_list_orders(client, auth_headers):
    _checkout(client, auth_headers)
    resp = client.get("/api/orders", headers=auth_headers)
    assert resp.status_code == 200
    assert len(resp.json()) == 1


def test_cancel_order_within_window_succeeds(client, auth_headers):
    order = _checkout(client, auth_headers).json()
    resp = client.post(f"/api/orders/{order['id']}/cancel", headers=auth_headers)
    assert resp.status_code == 200
    assert resp.json()["status"] == "CANCELLED"


def test_cancel_order_after_48h_window_fails(client, auth_headers):
    order = _checkout(client, auth_headers).json()

    db = database_module.SessionLocal()
    try:
        db_order = db.get(Order, order["id"])
        db_order.cancel_window_expires_at = datetime.now(timezone.utc) - timedelta(hours=1)
        db.commit()
    finally:
        db.close()

    resp = client.post(f"/api/orders/{order['id']}/cancel", headers=auth_headers)
    assert resp.status_code == 400
    assert "48 hours" in resp.json()["detail"]


def test_buy_again_adds_items_to_cart(client, auth_headers):
    order = _checkout(client, auth_headers).json()
    resp = client.post(f"/api/orders/{order['id']}/buy-again", headers=auth_headers)
    assert resp.status_code == 200
    assert len(resp.json()["items"]) == 1
