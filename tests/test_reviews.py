def _first_book_id(client):
    return client.get("/api/books").json()["items"][0]["id"]


def test_create_review_requires_auth(client):
    book_id = _first_book_id(client)
    resp = client.post(f"/api/books/{book_id}/reviews", json={"rating": 5, "comment": "Great!"})
    assert resp.status_code == 401


def test_create_and_list_review(client, auth_headers):
    book_id = _first_book_id(client)
    resp = client.post(
        f"/api/books/{book_id}/reviews",
        json={"rating": 5, "comment": "Loved it"},
        headers=auth_headers,
    )
    assert resp.status_code == 201
    assert resp.json()["rating"] == 5

    resp = client.get(f"/api/books/{book_id}/reviews")
    assert resp.status_code == 200
    assert len(resp.json()) == 1


def test_review_updates_book_avg_rating(client, auth_headers):
    book_id = _first_book_id(client)
    client.post(
        f"/api/books/{book_id}/reviews", json={"rating": 1, "comment": "Meh"}, headers=auth_headers
    )
    book = client.get(f"/api/books/{book_id}").json()
    assert book["avg_rating"] <= 4.2
