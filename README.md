# 📚 BookNest — Microservices E-Commerce Bookstore Platform

A production-ready, fully Dockerized, microservices-based e-commerce bookstore built with **Spring Boot 3.2**, **Spring Security + JWT**, **Spring Data JPA**, **Thymeleaf + Bootstrap 5**, **MySQL**, and **Docker Compose**.

## 🏗️ Architecture

```
┌─────────────────┐     REST     ┌──────────────┐
│   booknest-web  │◄────────────►│ auth-service  │ :8081
│   (Thymeleaf)   │              │ book-service  │ :8082
│     :8080       │              │ cart-service   │ :8083
│                 │              │ order-service  │ :8084
│   MVC Frontend  │              │ wallet-service │ :8085
│   Controller    │              │ review-service │ :8086
│                 │              │ notif-service  │ :8087
└─────────────────┘              │ wishlist-svc   │ :8088
                                 └──────────────┘
                                        │
                                 ┌──────────────┐
                                 │    MySQL 8    │ :3306
                                 │  (8 databases)│
                                 └──────────────┘
```

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose
- (Optional) Java 17 + Maven for local dev

### Run with Docker Compose

```bash
cd BookNest
docker-compose up --build
```

This will:
1. Start MySQL with 8 separate databases
2. Build and start all 9 microservices
3. Seed sample books data

### Access the Application

| Service | URL |
|---------|-----|
| **BookNest Store** | http://localhost:8080 |
| Auth Service Swagger | http://localhost:8081/swagger-ui.html |
| Book Service Swagger | http://localhost:8082/swagger-ui.html |
| Cart Service Swagger | http://localhost:8083/swagger-ui.html |
| Order Service Swagger | http://localhost:8084/swagger-ui.html |
| Wallet Service Swagger | http://localhost:8085/swagger-ui.html |
| Review Service Swagger | http://localhost:8086/swagger-ui.html |
| Notification Service | http://localhost:8087/swagger-ui.html |
| Wishlist Service | http://localhost:8088/swagger-ui.html |

### Default Admin Account
```
Email: admin@booknest.com
Password: admin123
```

## 📦 Microservices

| # | Service | Port | Database | Description |
|---|---------|------|----------|-------------|
| 1 | auth-service | 8081 | booknest_auth | JWT auth, registration, login |
| 2 | book-service | 8082 | booknest_books | Book CRUD, search, filtering |
| 3 | cart-service | 8083 | booknest_cart | Shopping cart management |
| 4 | order-service | 8084 | booknest_orders | Order placement & tracking |
| 5 | wallet-service | 8085 | booknest_wallet | Digital wallet & transactions |
| 6 | review-service | 8086 | booknest_reviews | Book reviews & ratings |
| 7 | notification-service | 8087 | booknest_notifications | In-app notifications |
| 8 | wishlist-service | 8088 | booknest_wishlist | Wishlist management |
| 9 | booknest-web | 8080 | - | Thymeleaf MVC frontend |

## 🔐 Authentication

- JWT-based authentication with 24-hour token expiry
- BCrypt password hashing
- Role-based access: ADMIN and CUSTOMER
- Stateless API authentication

## 💰 Payment

- **COD** (Cash on Delivery)
- **Wallet** payment with balance validation
- Every transaction creates a Statement record
- Automatic refund on order cancellation

## 📄 API Endpoints

### Auth Service
- `POST /auth/register` — Register user
- `POST /auth/login` — Login
- `POST /auth/logout` — Logout
- `POST /auth/refresh` — Refresh JWT
- `GET /auth/profile` — Get profile

### Book Service
- `GET /books` — List all books
- `GET /books/{id}` — Get book details
- `POST /books` — Create book (Admin)
- `PUT /books/{id}` — Update book (Admin)
- `DELETE /books/{id}` — Delete book (Admin)
- `GET /books/search?keyword=` — Search books
- `GET /books/filter?genre=&minPrice=&maxPrice=` — Filter
- `GET /books/featured` — Featured books

### Cart Service
- `GET /cart/{userId}` — Get cart
- `POST /cart/{userId}/items` — Add item
- `PUT /cart/{userId}/items/{itemId}?quantity=` — Update qty
- `DELETE /cart/{userId}/items/{itemId}` — Remove item
- `DELETE /cart/{userId}` — Clear cart

### Order Service
- `POST /orders` — Place order
- `GET /orders/user/{userId}` — User orders
- `GET /orders/{orderId}` — Order details
- `PUT /orders/{orderId}/status?status=` — Update status (Admin)
- `PUT /orders/{orderId}/cancel` — Cancel order

### Wallet Service
- `POST /wallet/{userId}` — Create wallet
- `GET /wallet/{userId}` — Get balance
- `POST /wallet/{userId}/deposit` — Add money
- `POST /wallet/{userId}/deduct` — Deduct money
- `GET /wallet/{userId}/statements` — Transaction history

### Review Service
- `POST /reviews` — Add review
- `PUT /reviews/{id}` — Update review
- `DELETE /reviews/{id}` — Delete review
- `GET /reviews/book/{bookId}` — Book reviews
- `GET /reviews/book/{bookId}/average` — Average rating

### Notification Service
- `POST /notifications` — Create notification
- `GET /notifications/user/{userId}` — Get notifications
- `PUT /notifications/{id}/read` — Mark as read
- `PUT /notifications/user/{userId}/read-all` — Mark all read
- `GET /notifications/user/{userId}/unread-count` — Unread count

### Wishlist Service
- `GET /wishlist/{userId}` — Get wishlist
- `POST /wishlist/{userId}/items` — Add item
- `DELETE /wishlist/{userId}/items/{itemId}` — Remove item
- `DELETE /wishlist/{userId}` — Clear wishlist
- `POST /wishlist/{userId}/items/{itemId}/move-to-cart` — Move to cart

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2 |
| Security | Spring Security, JWT (jjwt 0.12.5) |
| Database | MySQL 8, Spring Data JPA |
| Frontend | Thymeleaf, Bootstrap 5 |
| API Docs | SpringDoc OpenAPI (Swagger) |
| Build | Maven |
| DevOps | Docker, Docker Compose |

## 📁 Project Structure

```
BookNest/
├── docker-compose.yml
├── .env
├── init-db.sql
├── README.md
├── auth-service/
├── book-service/
├── cart-service/
├── order-service/
├── wallet-service/
├── review-service/
├── notification-service/
├── wishlist-service/
└── booknest-web/
```

Each service follows the layered architecture:
```
service/
├── Dockerfile
├── pom.xml
└── src/main/java/com/booknest/<service>/
    ├── <Service>Application.java
    ├── entity/
    ├── dto/
    ├── repository/
    ├── service/
    ├── controller/
    └── exception/
```

## 📋 License

MIT License — Built for educational and production use.
