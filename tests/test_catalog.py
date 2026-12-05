def test_list_categories_seeded(client):
    resp = client.get("/api/categories")
    assert resp.status_code == 200
    assert len(resp.json()) > 0


def test_list_authors_seeded(client):
    resp = client.get("/api/authors")
    assert resp.status_code == 200
    assert len(resp.json()) > 0


def test_list_books_returns_seeded_books(client):
    resp = client.get("/api/books")
    assert resp.status_code == 200
    body = resp.json()
    assert body["total"] > 0
    assert len(body["items"]) > 0


def test_list_books_filter_by_category(client):
    categories = client.get("/api/categories").json()
    slug = categories[0]["slug"]
    resp = client.get(f"/api/books?category={slug}")
    assert resp.status_code == 200
    for book in resp.json()["items"]:
        assert book["category"]["slug"] == slug


def test_list_books_search(client):
    resp = client.get("/api/books?search=Focus")
    assert resp.status_code == 200
    assert any("Focus" in b["title"] for b in resp.json()["items"])


def test_get_book_by_id(client):
    first_book = client.get("/api/books").json()["items"][0]
    resp = client.get(f"/api/books/{first_book['id']}")
    assert resp.status_code == 200
    assert resp.json()["id"] == first_book["id"]


def test_get_book_not_found(client):
    resp = client.get("/api/books/999999")
    assert resp.status_code == 404


def test_related_books(client):
    first_book = client.get("/api/books").json()["items"][0]
    resp = client.get(f"/api/books/{first_book['id']}/related")
    assert resp.status_code == 200
    for b in resp.json():
        assert b["id"] != first_book["id"]


def test_bestsellers_and_new_launches(client):
    assert client.get("/api/books/bestsellers").status_code == 200
    assert client.get("/api/books/new-launches").status_code == 200
    assert client.get("/api/books/recommended").status_code == 200
