# Book Worm — E-Bookstore Backend API

A FastAPI + PostgreSQL backend for an e-commerce bookstore platform, built for the AI Specialist Capstone project. Implements the full customer journey from the wireframes: browse catalogue → cart → checkout → payment → order history → 48-hour cancellation.

## Tech Stack

- **Python 3.12**, **FastAPI**, **Uvicorn**
- **SQLAlchemy 2.x** ORM, **PostgreSQL** (falls back to SQLite if `DATABASE_URL` isn't set)
- **Pydantic v2** for request/response validation and automatic OpenAPI generation
- **JWT auth** (python-jose) + **bcrypt** password hashing (passlib)
- **pytest** + FastAPI `TestClient` for automated tests (run against in-memory SQLite)

## Project Structure

```
app/
  main.py          FastAPI app, routers, CORS, startup seeding
  config.py        Settings (DB URL, JWT secret) via pydantic-settings
  database.py      SQLAlchemy engine/session
  models/          ORM models: User, Address, Category, Author, Book, CartItem,
                    Wishlist, Order, OrderItem, Payment, Review, Coupon
  schemas/         Pydantic DTOs
  routers/         auth, catalog, cart, wishlist, addresses, orders, payments, reviews, wallet
  services/        Business logic (checkout totals, 48h cancel rule, buy-again)
  security.py      JWT + password hashing + current-user dependency
  seed.py          Sample categories/authors/books/demo user on first run
tests/             pytest suite (35 tests) covering every router
docs/openapi.yaml  Exported OpenAPI 3.1 spec (26 endpoints)
scripts/export_openapi.py   Regenerates docs/openapi.yaml
```

## Setup

```powershell
python -m venv .venv
.venv\Scripts\pip install -r requirements.txt
copy .env.example .env
```

Edit `.env` to point at your PostgreSQL instance (or delete `DATABASE_URL` to use a local SQLite file automatically).

### Database (PostgreSQL)

```sql
CREATE USER bookworm_user WITH PASSWORD 'bookworm_pass';
CREATE DATABASE bookworm_db OWNER bookworm_user;
```

## Run

```powershell
.venv\Scripts\python.exe -m uvicorn app.main:app --reload --port 8000
```

- API root: http://127.0.0.1:8000/
- Swagger UI: http://127.0.0.1:8000/docs
- A demo user and ~9 sample books/categories/authors are seeded automatically on first startup.
  - Demo login: `demo@bookworm.com` / `Demo@1234`

## Test

```powershell
.venv\Scripts\python.exe -m pytest -v
```

35 tests covering auth, catalog filtering/search, cart, checkout (incl. gift points/coupons), the 48-hour order cancellation window, payments, and reviews — all run against an isolated in-memory SQLite DB.

## Regenerate OpenAPI Spec

```powershell
$env:PYTHONPATH = "."
.venv\Scripts\python.exe scripts\export_openapi.py
```

## API Overview

| Area | Endpoints |
|---|---|
| Auth | register, login, me |
| Catalog | categories, authors, books (filter/search/sort), bestsellers, new-launches, recommended, related |
| Cart | get/add/update/remove |
| Wishlist | get/add/remove |
| Addresses | CRUD |
| Orders | checkout, list, get, cancel (48h window), buy-again |
| Payments | initiate, status |
| Reviews | list/create per book |
| Wallet | gift points balance |

See `docs/openapi.yaml` or `/docs` for the full contract.
