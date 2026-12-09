# Book Worm — E-Bookstore Backend API Platform
**Applied AI Specialist — Cloud FullStack Capstone Project**  
*Developed and Architected with **IBM Bob Agentic AI Assistant***

---

## 🌟 Executive Summary

**Book Worm** is an enterprise-grade e-commerce bookstore backend platform designed and implemented using **IBM Bob** as the primary agentic development tool. The platform implements the end-to-end customer journey from wireframes: browse catalog &rarr; search/filter &rarr; cart &rarr; checkout &rarr; payment &rarr; order history &rarr; 48-hour cancellation &rarr; Buy It Again reordering.

This repository features:
1. **Contract-First API Design (OpenAPI 3.0)**: Standardized specification covering 10 core data entities and 26 RESTful endpoints.
2. **Spring Boot Backend (`springboot-backend/`)**: Java 17, Spring Data JPA, Spring Security with JWT, PostgreSQL, Jakarta Bean Validation, and Swagger UI.
3. **FastAPI Backend (`app/`)**: Python 3.12, SQLAlchemy 2.0, Pydantic v2, PostgreSQL/SQLite fallback, and automated pytest suite (35/35 passing).
4. **IBM Bob Agentic Development Documentation**: Full agent development logs ([`docs/IBM_BOB_DEVELOPMENT_LOG.md`](docs/IBM_BOB_DEVELOPMENT_LOG.md)) and video presentation recording guide ([`docs/VIDEO_PRESENTATION_SCRIPT.md`](docs/VIDEO_PRESENTATION_SCRIPT.md)).

---

## 🏗️ Architecture & Core Entities

```mermaid
erDiagram
    User ||--o{ Address : "has"
    User ||--o{ CartItem : "maintains"
    User ||--o{ Wishlist : "bookmarks"
    User ||--o{ Order : "places"
    User ||--o{ Review : "writes"
    User ||--o{ GiftPointsTransaction : "tracks"

    Category ||--o{ Book : "categorizes"
    Brand ||--o{ Book : "publishes"
    Book ||--o{ CartItem : "referenced in"
    Book ||--o{ Wishlist : "referenced in"
    Book ||--o{ OrderItem : "ordered as"
    Book ||--o{ Review : "reviewed in"

    Order ||--|{ OrderItem : "contains"
    Order ||--o{ Payment : "settled via"
    Address ||--o{ Order : "delivers to"
```

### Core Data Entities

- **User**: id, name, email, password, role (`REGISTERED`, `GUEST`), gift points balance.
- **Book / Product**: id, title, author, authorBio, description, price, category, brand/publisher, format (`PAPERBACK`, `EBOOK`, `HARDCOVER`), language, rating, stock, delivery estimate, cover image URL, sales count.
- **Category & Brand**: Hierarchical catalog navigation and brand filtering.
- **Cart & CartItem**: Active user cart items with quantity mutation and stock check.
- **Order & OrderItem**: Order lifecycle status (`PLACED`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`), subtotal, tax, delivery fee, discounts, and cancellation window expiration.
- **Payment**: Payment methods (`CREDIT_CARD`, `DEBIT_CARD`, `UPI`, `WALLET`, `COD`), transaction reference, and settlement status.
- **Review**: Customer ratings (1–5 stars) with automatic dynamic recalculation of book average ratings.
- **Wishlist**: Saved book items for quick re-access.
- **GiftPoints / Wallet**: Loyalty balance tracking and ledger transaction logs.

---

## ⚡ Core Business Rules

1. **48-Hour Order Cancellation Rule**: Orders can be cancelled by the user within 48 hours of placement. Upon cancellation:
   - Order status transitions to `CANCELLED`.
   - Redeemed gift points are automatically refunded to the user's wallet.
   - Purchased item quantities are restocked into catalog inventory.
2. **"Buy It Again" Reordering**: Re-adds all line items from a historical order into the active shopping cart with one click.
3. **Multi-Factor Checkout Engine**:
   - Standard Tax Rate: 12% on book subtotal.
   - Delivery Fees: Free delivery for orders $\ge ₹500$, otherwise $₹40$.
   - Discount Stack: Promotional coupon percentage deduction + Loyalty Gift Points ($1 \text{ pt} = ₹1$).
4. **Dynamic Rating Aggregator**: Adding a customer review atomically updates the book's `avg_rating` and `reviews_count`.

---

## 📁 Repository Structure

```
AI_Backend_Capstone_Project/
├── springboot-backend/           # Complete Spring Boot 3.4 + Java 17 + PostgreSQL Backend
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/bookworm/
│       │   ├── BookWormApplication.java
│       │   ├── config/           # Security, JWT, OpenAPI, Data Seeder
│       │   ├── entity/           # JPA Entities (User, Book, Order, Payment, etc.)
│       │   ├── repository/       # Spring Data Repositories
│       │   ├── dto/              # Record DTOs & Payloads
│       │   ├── service/          # Domain Services & Business Rules
│       │   ├── controller/       # REST Controllers
│       │   └── exception/        # Global Exception Handler
│       └── main/resources/
│           └── application.properties
├── app/                          # FastAPI + Python 3.12 Backend
│   ├── main.py, config.py, database.py, security.py, seed.py
│   ├── models/                   # SQLAlchemy 2.0 ORM Models
│   ├── schemas/                  # Pydantic v2 DTOs
│   ├── routers/                  # API Endpoints
│   └── services/                 # Checkout, Cancellation & Buy-Again Logic
├── docs/
│   ├── openapi.yaml              # Complete OpenAPI 3.0 Specification
│   ├── IBM_BOB_DEVELOPMENT_LOG.md# Detailed IBM Bob Agentic Assistant Log
│   └── VIDEO_PRESENTATION_SCRIPT.md# 3-Minute Capstone Video Recording Script
├── frontend/                     # Interactive SPA Demo Client (HTML5/CSS3/ES6)
├── tests/                        # 35 Automated Pytest Test Cases
└── requirements.txt
```

---

## 🚀 Setup & Execution Guide

### Option A: Spring Boot Backend (Java 17 + PostgreSQL)

```powershell
cd springboot-backend

# Build with Maven
mvn clean install

# Run the Spring Boot Application
mvn spring-boot:run
```

- **API Base URL**: `http://localhost:8080/`
- **Swagger UI Interactive Docs**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON Spec**: `http://localhost:8080/api-docs`

---

### Option B: FastAPI Backend (Python 3.12)

```powershell
# Create virtual environment and install dependencies
python -m venv .venv
.venv\Scripts\pip install -r requirements.txt

# Run Uvicorn server (auto-seeds demo user and catalog)
.venv\Scripts\python -m uvicorn app.main:app --reload --port 8000
```

- **API Base URL**: `http://127.0.0.1:8000/`
- **Swagger UI**: `http://127.0.0.1:8000/docs`
- **Demo Credentials**: `demo@bookworm.com` / `Demo@1234`

---

## 🧪 Testing & Quality Assurance

Run the comprehensive automated test suite (35 tests covering all routers, business rules, and security checks):

```powershell
.venv\Scripts\pytest -v
```

All 35 tests run against an isolated in-memory test database and verify:
- User registration, login, and JWT bearer authentication.
- Catalog category/brand queries, search keyword filtering, and sorting.
- Cart item lifecycle and zero-quantity removal.
- Checkout calculations, gift points redemption, and coupon discounts.
- 48-hour order cancellation window and refund logic.
- "Buy Again" cart repopulation.
- Payment gateway confirmation and dynamic review aggregation.

---

## 🎬 Capstone Video Presentation

A ready-to-record 3-minute video presentation script specifically demonstrating how **IBM Bob** was utilized as the agentic assistant is available in:
👉 [`docs/VIDEO_PRESENTATION_SCRIPT.md`](docs/VIDEO_PRESENTATION_SCRIPT.md)
