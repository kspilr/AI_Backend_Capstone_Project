# Capstone Project Video Presentation Script (3 Minutes)
**Topic:** Developing the Book Worm E-Bookstore Backend using IBM Bob  
**Candidate Program:** Applied AI Specialist — Cloud FullStack Capstone Project  
**Target Duration:** ~3 minutes (180 seconds)

---

## Video Outline & Timestamp Breakdown

| Timestamp | Section | Visual Focus / Action |
|---|---|---|
| **0:00 - 0:30** | Introduction & Problem Scope | Show GitHub Repository & Project README |
| **0:30 - 1:15** | Agentic Workflow with IBM Bob | Show OpenAPI 3.0 Spec & IBM Bob Prompts |
| **1:15 - 2:00** | Architecture, Spring Boot & PostgreSQL | Walk through Entity, Service & Controller code |
| **2:00 - 2:35** | Core Business Rules & Execution Demo | Showcase 48h Cancellation, Buy Again & Swagger UI |
| **2:35 - 3:00** | Testing, Key Takeaways & Conclusion | Run automated test suite & wrap up |

---

## Detailed Word-for-Word Script

### 1. Introduction & Project Scope (0:00 - 0:30)
> *"Hello, everyone! My name is [Your Name], and in this video, I will demonstrate how I designed and developed the backend solution for **Book Worm**, an e-commerce bookstore platform, utilizing **IBM Bob** as my primary agentic AI engineering tool.*
>
> *The objective of this Capstone project was to implement the full customer journey: from catalog browsing and brand/category filtering to shopping cart operations, multi-step checkout with gift point redemption, simulated payments, and post-order features like order history, re-ordering, and a 48-hour order cancellation window."*

---

### 2. Contract-First API Design with IBM Bob (0:30 - 1:15)
> *"To ensure a solid engineering foundation, I adopted a **Contract-First API approach** using **IBM Bob**.
>
> I prompted IBM Bob with the project brief and wireframe requirements to generate a complete **OpenAPI 3.0 specification**. IBM Bob decomposed the problem into 10 core entities—including Users, Roles, Books with multiple formats, Categories, Brands, Cart, Orders, Payments, Reviews, and Loyalty Wallets—and defined over 25 RESTful endpoints with request validation schemas, proper HTTP status codes, and pagination.
>
> Using IBM Bob's interactive code analysis and refinement capabilities, we validated edge cases such as token expiration, input constraints, and error response formats."*

---

### 3. Layered Backend Generation & Implementation (1:15 - 2:00)
> *"Next, I leveraged IBM Bob to scaffold and implement our production-ready backend in **Spring Boot 3 with Java 17 and PostgreSQL**.
>
> IBM Bob generated a clean, layered architecture adhering to enterprise standards:
> 1. **JPA Entities & Spring Data Repositories** with custom JPQL queries for catalog search, bestsellers, new launches, and personalized recommendations.
> 2. **Security Configuration** utilizing stateless JWT authentication and salted BCrypt password hashing.
> 3. **DTOs and Request Validation** utilizing Jakarta Bean Validation to ensure robust payload integrity."*

---

### 4. Domain Logic & Business Rules (2:00 - 2:35)
> *"A key highlight of this project was using IBM Bob to implement complex business rules:
> - **The 48-Hour Cancellation Rule**: When an order is placed, a cancellation expiration timestamp is computed. If the user cancels within 48 hours, the order is cancelled, inventory is restocked, and redeemed gift points are credited back to their wallet.
> - **The 'Buy Again' feature**: IBM Bob built service logic that fetches historical order items and repopulates them directly into the active cart for frictionless reordering.
> - **Checkout Engine**: Automatically calculating 12% tax, applying tiered delivery fees with free delivery thresholds above ₹500, and stacking promotional coupon discounts with loyalty gift points."*

---

### 5. Validation, Testing & Conclusion (2:35 - 3:00)
> *"To verify quality and reliability, we ran our automated test suite covering all critical customer flows—authentication, catalog queries, cart mutations, checkout calculations, payment status updates, and review aggregation.
>
> In conclusion, utilizing **IBM Bob** as an agentic AI assistant enabled me to accelerate the development lifecycle—from conceptual wireframes to API contract design, Spring Boot implementation, and automated testing—while maintaining high standards of code quality and security.
>
> Thank you for watching!"*

---

## Presentation Checklist for Recording

- [ ] Mention **IBM Bob** explicitly as your primary agentic tool.
- [ ] Show the **OpenAPI 3.0 contract** ([`docs/openapi.yaml`](openapi.yaml)).
- [ ] Walk through the **Spring Boot project structure** ([`springboot-backend/`](../springboot-backend/)).
- [ ] Highlight the **48-hour cancellation** & **Buy Again** business logic.
- [ ] Show the Swagger UI or automated test results.
- [ ] Keep video duration between **2:45** and **3:15** minutes.
