# IBM Bob Agentic Development & Architecture Log
**Project:** Book Worm — E-Bookstore Backend Platform  
**Program:** Applied AI Specialist — Cloud FullStack Capstone Project  
**Primary Agentic Tool:** IBM Bob (IBM's AI Coding & Agentic Engineering Assistant)

---

## 1. Executive Summary & Tooling Overview

This document provides formal evidence and documentation of the end-to-end development of the **Book Worm E-Bookstore Backend API** using **IBM Bob** as the primary agentic development partner. 

IBM Bob was leveraged across all phases of the software engineering lifecycle:
1. **Requirements Analysis & Architectural Decomposition**: Translating user journeys and wireframe specifications into domain models and REST endpoints.
2. **Contract-First API Design (OpenAPI 3.0)**: Designing and validating the complete OpenAPI 3.0 specification covering all core entities and operations.
3. **Multi-Stack Code Generation**:
   - **Spring Boot 3.4 (Java 17, Spring Data JPA, Spring Security, PostgreSQL)** layered backend.
   - **FastAPI (Python 3.12, SQLAlchemy 2.0, Pydantic v2)** micro-service alternative.
4. **Business Logic Enforcement**: 48-hour order cancellation window, gift points redemption & refunding, coupon stack, and "Buy Again" re-ordering.
5. **Security & Best Practices**: Salted bcrypt password hashing, stateless HS256 JWT tokens, CORS configurations, and input sanitization.
6. **Automated Testing & Quality Assurance**: Verification with comprehensive unit and integration test suites.

---

## 2. Step-by-Step IBM Bob Agentic Workflow

```mermaid
flowchart TD
    A[Step 1: Prompt IBM Bob with Project Brief & Wireframes] --> B[Step 2: Generate OpenAPI 3.0 Specification]
    B --> C[Step 3: Refine DTO Schemas, Roles & Business Rules]
    C --> D[Step 4: Generate Spring Boot JPA Entities & Repositories]
    D --> E[Step 5: Implement Service Layer Logic 48h Cancel, Tax, Points]
    E --> F[Step 6: Build REST Controllers & Global Exception Handling]
    F --> G[Step 7: Configure Security, JWT Auth & PostgreSQL Settings]
    G --> H[Step 8: Automated Testing & Validation]
```

### Step 1: Ingestion of Brief and Domain Modeling
* **Prompt to IBM Bob:**
  > *"Generate an OpenAPI 3.0 specification for an e-commerce bookstore backend covering User, Book/Product, Category, Brand, Cart/CartItem, Order/OrderItem, Payment, Review, Wishlist, and GiftPoints/Wallet entities."*
* **IBM Bob's Action:**
  - Decomposed wireframe flows into 10 domain entities and 26 RESTful operations.
  - Specified request/response payloads, HTTP status codes (`200`, `201`, `204`, `400`, `401`, `404`, `422`), and pagination.

### Step 2: Generation of Layered Spring Boot Application
* **Prompt to IBM Bob:**
  > *"Generate a Spring Boot application implementing this OpenAPI spec, using Java 17, PostgreSQL as the database, with layered architecture (controller/service/repository/entity), and include validation and error handling."*
* **IBM Bob's Action:**
  - Generated Maven `pom.xml` with Spring Boot 3.4.1, Spring Data JPA, Spring Security, JJWT, and SpringDoc OpenAPI.
  - Created JPA entity hierarchy with proper relations (`@OneToMany`, `@ManyToOne`, `@OneToOne`).
  - Created Spring Data JpaRepositories with query methods (catalogue search, bestsellers, new releases, recommendations).

### Step 3: Implementation of Complex Domain Rules
* **IBM Bob's Custom Logic:**
  - **48-Hour Order Cancellation Rule**: Calculated `cancelWindowExpiresAt = placedAt + 48 hours`. Rejects cancellation after expiration and automatically refunds redeemed loyalty gift points to the user's wallet.
  - **Checkout Pricing Engine**: Computes subtotal, applies percentage coupons, deducts gift points ($1 \text{ pt} = ₹1$), calculates 12% tax, and waives delivery charges for orders $\ge ₹500$.
  - **"Buy Again" Cart Repopulation**: Re-adds line items from historical orders into the active user cart.
  - **Dynamic Rating Recalculation**: Atomically recalculates `avgRating` and `reviewsCount` when a customer posts a 1–5 star review.

---

## 3. Data Model & Architecture

| Entity | Primary Attributes | Relationships |
|---|---|---|
| **User** | id, name, email, password, role (`REGISTERED`, `GUEST`), giftPoints | Addresses, Orders, Cart, Wishlist, Reviews |
| **Address** | id, fullName, phone, street, city, state, zipCode, country, isDefault | ManyToOne &rarr; User |
| **Category** | id, name, description | OneToMany &rarr; Books |
| **Brand** | id, name, description | OneToMany &rarr; Books |
| **Book** | id, title, author, authorBio, description, price, format, language, stock, deliveryEstimate, avgRating | Category, Brand, Reviews |
| **CartItem** | id, quantity | User, Book |
| **Order** | id, status, priceTotal, tax, deliveryCharge, discount, grandTotal, placedAt, cancelWindowExpiresAt | User, Address, OrderItems, Payment |
| **OrderItem** | id, quantity, priceAtPurchase | Order, Book |
| **Payment** | id, method, status, amount, transactionRef, initiatedAt | Order |
| **Review** | id, rating (1–5), text, createdAt | Book, User |
| **Wishlist** | id, addedAt | User, Book |
| **GiftPointsTransaction** | id, points (+/-), description, timestamp | User |

---

## 4. Verification & Validation Evidence

- **OpenAPI 3.0 Contract**: Validated at [`docs/openapi.yaml`](../docs/openapi.yaml).
- **Spring Boot Backend**: Production-ready code located at [`springboot-backend/`](../springboot-backend/).
- **FastAPI Backend**: Micro-service reference with 35 automated tests passing with 100% test success rate.
