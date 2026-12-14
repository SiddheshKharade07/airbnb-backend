# Airbnb— Hotel Booking Backend

A RESTful hotel booking platform built with **Java 21, Spring Boot, PostgreSQL, Spring Security, JWT, and Stripe**. The project models the core backend workflows of an accommodation-booking application: hotel and room management, availability search, inventory reservations, dynamic pricing, guest management, and online payments.

> **Project type:** Backend REST API  
> **Base URL:** `http://localhost:8080/api/v1`  
> **Build tool:** Maven

---

## Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Core Booking Workflow](#core-booking-workflow)
- [Booking and Inventory Design](#booking-and-inventory-design)
- [API Reference](#api-reference)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Important Implementation Notes](#important-implementation-notes)

---

## Features

### Authentication and authorization
- User registration and login.
- Stateless authentication using JSON Web Tokens (JWT).
- Refresh-token flow using an HTTP-only cookie.
- Password hashing with BCrypt.
- Role-based access for `GUEST` and `HOTEL_MANAGER`.
- Protected user, booking, and hotel-management operations.

### Hotel and room management
- Create, retrieve, update, delete, and activate hotels.
- Associate rooms with hotels.
- Maintain room type, base price, capacity, amenities, photos, and room count.
- Restrict hotel-management operations to authorized hotel managers and verify resource ownership in service logic.

### Hotel discovery and availability
- Search hotels by city, date range, and required room count.
- Return paginated hotel pricing results.
- Retrieve detailed hotel information.
- Check availability using daily room inventory.

### Booking management
- Initialize a booking after checking available inventory.
- Temporarily reserve inventory while a booking is being completed.
- Add, view, update, and remove guest details.
- Retrieve a user's bookings and booking status.
- Cancel confirmed bookings and initiate a refund through Stripe.

### Dynamic pricing
- Calculate booking prices using a composable pricing-strategy design.
- Apply base pricing together with surge, occupancy, urgency, and holiday pricing strategies.
- Support inventory-level surge factors.

### Payments and reporting
- Create Stripe Checkout sessions for bookings.
- Confirm payments through a Stripe webhook.
- Generate hotel booking and revenue reports for a date range.

### API consistency
- DTO-based request and response models.
- Request validation with Jakarta Validation.
- Centralized exception handling and standardized API responses.
- Entity-to-DTO mapping with ModelMapper.

---

## Technology Stack

| Area | Technologies |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1.2 |
| Web | Spring MVC |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Security | Spring Security, JWT (JJWT 0.12.6), BCrypt |
| Payments | Stripe Java SDK 32.1.0 |
| Validation | Jakarta Bean Validation |
| Object mapping | ModelMapper 3.2.4 |
| Boilerplate reduction | Lombok |
| Build | Maven, Maven Wrapper |
| Testing | JUnit 5, Spring Boot Test |

---

## Architecture

The application follows a layered Spring Boot structure:

```text
Client (Postman / Frontend)
          |
          v
    REST Controllers
          |
          v
       Services  --------------------> Pricing Strategies
          |                                  |
          v                                  v
     Repositories                       Price calculation
          |
          v
      PostgreSQL

Cross-cutting components:
  Spring Security + JWT filter
  Global exception / response handlers
  Stripe Checkout + payment webhook
```

**Layer responsibilities**

- **Controller:** Exposes REST endpoints, accepts DTOs, and returns HTTP responses.
- **Service:** Implements booking, inventory, hotel, user, and payment workflows.
- **Repository:** Handles persistence and custom JPQL queries, including inventory locking and updates.
- **Entity:** Represents the relational domain model.
- **DTO:** Defines the API contract independently of persistence entities.
- **Security:** Authenticates requests and enforces role-based access.
- **Strategy:** Composes pricing rules to calculate daily and total booking prices.

---

## Core Booking Workflow

```mermaid
sequenceDiagram
    autonumber
    actor Guest
    participant API
    participant BookingService
    participant Inventory
    participant Stripe

    Guest->>API: POST /bookings/init
    API->>BookingService: Initialize booking
    BookingService->>Inventory: Lock and check available dates
    Inventory-->>BookingService: Available inventory
    BookingService->>Inventory: Increase reserved count
    BookingService-->>API: Booking (RESERVED)
    API-->>Guest: Booking details

    Guest->>API: POST /bookings/{id}/addGuests
    API->>BookingService: Save guest details
    BookingService-->>API: Booking (GUESTS_ADDED)

    Guest->>API: POST /bookings/{id}/payments
    API->>BookingService: Create checkout session
    BookingService->>Stripe: Create Checkout Session
    Stripe-->>BookingService: Checkout URL
    API-->>Guest: sessionUrl

    Stripe->>API: checkout.session.completed webhook
    API->>BookingService: Capture payment event
    BookingService->>Inventory: Move reserved count to booked count
    BookingService-->>API: Booking (CONFIRMED)
```

The booking lifecycle uses these statuses:

| Status | Meaning |
|---|---|
| `RESERVED` | Inventory has been reserved for the booking. |
| `GUESTS_ADDED` | Guest information has been added. |
| `PAYMENT_PENDING` | A Stripe Checkout session has been created and payment is pending. |
| `CONFIRMED` | The payment webhook has confirmed the booking. |
| `CANCELLED` | The booking has been cancelled. |
| `EXPIRED` | Booking status available for expired-booking handling. |

A booking is subject to a **10-minute expiry check** during guest addition and payment initiation.

---

## Booking and Inventory Design

Inventory is maintained per room and date. Each inventory record tracks:

- `totalCount` — total rooms available for that room type.
- `bookedCount` — rooms already confirmed as booked.
- `reservedCount` — rooms temporarily held by in-progress bookings.
- `closed` — whether the date is unavailable for booking.
- `price` — base daily inventory price.
- `surgeFactor` — multiplier used by the dynamic pricing strategy.

The availability calculation considers both confirmed and temporary reservations:

```text
available rooms = totalCount - bookedCount - reservedCount
```

The application uses pessimistic write locking for key inventory lookup/update operations to reduce the risk of concurrent booking requests reserving the same inventory.

When a room is created, daily inventory is initialized for approximately one year.

### Dynamic pricing strategies

The pricing service composes the following strategies around the base price:

1. Base pricing
2. Surge pricing
3. Occupancy pricing
4. Urgency pricing
5. Holiday pricing

The final booking amount is calculated from the daily prices and requested room count.

---

## API Reference

All endpoints are prefixed with:

```text
http://localhost:8080/api/v1
```

Protected endpoints require an access token:

```http
Authorization: Bearer <access-token>
```

### Authentication

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `POST` | `/auth/signup` | Register a user | Anonymous |
| `POST` | `/auth/login` | Authenticate and receive an access token | Anonymous |
| `POST` | `/auth/refresh` | Issue a new access token using the refresh-token cookie | Anonymous |

### Hotel discovery

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/hotels/search` | Search hotels by city, dates, and room count (request body: `HotelSearchRequest`) | Public |
| `GET` | `/hotels/{hotelId}/info` | Get hotel information | Public |

### Hotel management

These routes require the `HOTEL_MANAGER` role.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/admin/hotels` | Create a hotel |
| `GET` | `/admin/hotels` | List hotels |
| `GET` | `/admin/hotels/{hotelId}` | Get a hotel |
| `PUT` | `/admin/hotels/{hotelId}` | Update a hotel |
| `DELETE` | `/admin/hotels/{hotelId}` | Delete a hotel |
| `PATCH` | `/admin/hotels/{hotelId}/activate` | Activate a hotel |
| `GET` | `/admin/hotels/{hotelId}/bookings` | List bookings for a hotel |
| `GET` | `/admin/hotels/{hotelId}/reports` | Get a hotel report |

Optional report query parameters:

```text
?startDate=2026-12-01&endDate=2026-12-31
```

If omitted, the implementation defaults to the previous month through the current date.

### Room management

These routes require the `HOTEL_MANAGER` role.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/admin/hotels/{hotelId}/rooms` | Create a room for a hotel |
| `GET` | `/admin/hotels/{hotelId}/rooms` | List rooms in a hotel |
| `GET` | `/admin/hotels/{hotelId}/rooms/{roomId}` | Get a room |
| `PUT` | `/admin/hotels/{hotelId}/rooms/{roomId}` | Update a room |
| `DELETE` | `/admin/hotels/{hotelId}/rooms/{roomId}` | Delete a room |

### Inventory management

These routes require the `HOTEL_MANAGER` role and enforce room ownership.

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/admin/inventory/rooms/{roomId}` | Get inventory for a room |
| `PATCH` | `/admin/inventory/rooms/{roomId}` | Update inventory availability and surge factor |

### Bookings and guests

These routes require authentication.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/bookings/init` | Initialize a booking |
| `POST` | `/bookings/{bookingId}/addGuests` | Add guests (request body is a JSON array) |
| `GET` | `/bookings/{bookingId}/guests` | List guests for a booking |
| `PUT` | `/bookings/{bookingId}/updateGuest/{guestId}` | Update a guest |
| `DELETE` | `/bookings/{bookingId}/deleteGuest/{guestId}` | Remove a guest |
| `POST` | `/bookings/{bookingId}/payments` | Create a Stripe Checkout session |
| `POST` | `/bookings/{bookingId}/cancel` | Cancel a confirmed booking |
| `POST` | `/bookings/{bookingId}/status` | Get booking status |
| `GET` | `/users/myBookings` | Get the current user's bookings |

### User profile

These routes require authentication.

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/users/profile` | Get the current user's profile |
| `PUT` | `/users/profile` | Update the current user's profile |

### Stripe webhook

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/webhook/payments` | Receive and verify Stripe payment events |

The webhook verifies the `Stripe-Signature` header and handles the `checkout.session.completed` event to confirm the booking and update inventory.

---

## Getting Started

### Prerequisites

Install the following before running the project:

- Java 21
- PostgreSQL
- Git
- Stripe account and Stripe CLI (for payment integration)
- An IDE such as IntelliJ IDEA (optional)

### 1. Clone the repository

```bash
git clone <your-repository-url>
cd airBnbApp
```

### 2. Create the PostgreSQL database

Create a database for the application:

```sql
CREATE DATABASE airBnb;
```

The default local configuration expects PostgreSQL on port `5432`. You can change the connection settings through environment variables.

### 3. Configure environment variables

Set the following environment variables before starting the application:

| Variable | Purpose | Example |
|---|---|---|
| `DB_URL` | JDBC connection URL | `jdbc:postgresql://localhost:5432/airBnb` |
| `DB_USERNAME` | PostgreSQL username | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | Your local database password |
| `JWT_SECRET_KEY` | Secret used to sign JWTs | A long, randomly generated secret |
| `STRIPE_SECRET_KEY` | Stripe secret API key | `sk_test_...` |
| `STRIPE_WEBHOOK_SECRET` | Stripe webhook signing secret | `whsec_...` |
| `FRONTEND_URL` | Frontend base URL used for Checkout return URLs | `http://localhost:3000` |

Do not commit real database passwords, JWT secrets, or Stripe credentials. Keep them in your local environment or a secrets manager.

The application properties should reference these variables, for example:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/airBnb}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}

jwt.secretKey=${JWT_SECRET_KEY}
stripe.secret.key=${STRIPE_SECRET_KEY}
stripe.webhook.secret=${STRIPE_WEBHOOK_SECRET}
frontend.url=${FRONTEND_URL:http://localhost:3000}
```

### 4. Run the application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS / Linux:

```bash
./mvnw spring-boot:run
```

The API will be available at:

```text
http://localhost:8080/api/v1
```

---

## Configuration

The application uses `application.properties` for its configuration.

Important settings:

| Property | Description |
|---|---|
| `server.servlet.context-path` | API context path (`/api/v1`) |
| `spring.datasource.*` | PostgreSQL connection |
| `spring.jpa.hibernate.ddl-auto` | Hibernate schema management |
| `jwt.secretKey` | JWT signing secret |
| `stripe.secret.key` | Stripe API secret |
| `stripe.webhook.secret` | Stripe webhook signing secret |
| `frontend.url` | Checkout success/cancel redirect base URL |

For local development, the project currently uses Hibernate schema update. For production deployments, use a controlled database migration strategy and avoid exposing SQL/security debug logs.

### Stripe local webhook testing

Start the application, then run Stripe CLI in a separate terminal:

```bash
stripe listen --forward-to localhost:8080/api/v1/webhook/payments --events checkout.session.completed
```

Copy the webhook signing secret printed by Stripe CLI into `STRIPE_WEBHOOK_SECRET`.

Use Stripe test-mode credentials for local development. Never expose a live secret key or webhook secret in source control.

---

## Testing

Run the test suite:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

The repository includes a Spring Boot application context test (`contextLoads`). Add focused tests for booking lifecycle transitions, inventory concurrency, authorization, pricing strategies, and Stripe webhook handling as the project evolves.

---

## Project Structure

```text
src
├── main
│   ├── java/com/hnkharade/projects/airBnbApp
│   │   ├── advice/          # Global response and exception handling
│   │   ├── config/          # Application configuration
│   │   ├── controller/      # REST API controllers
│   │   ├── dto/             # Request and response DTOs
│   │   ├── entity/          # JPA entities and enums
│   │   ├── exception/       # Custom exceptions
│   │   ├── repository/      # Spring Data JPA repositories
│   │   ├── security/        # JWT authentication and security config
│   │   ├── service/         # Service contracts and implementations
│   │   ├── strategy/        # Dynamic pricing strategies
│   │   └── util/            # Shared utilities
│   └── resources/
│       └── application.properties
└── test/
    └── java/                # Automated tests
```

---

## Important Implementation Notes

- Hotel and room administration is protected by the `HOTEL_MANAGER` role.
- User-specific booking and profile operations require authentication.
- The booking service checks ownership before allowing guest and booking modifications.
- Inventory availability accounts for both booked and temporarily reserved rooms.
- Inventory queries use date-range comparisons with inclusive `BETWEEN` semantics in the current implementation. Align the API's date contract with your intended check-in/check-out convention before production use.
- The current booking expiry check is evaluated during guest addition and payment initiation. A background process for automatically releasing expired reservations is a separate production-hardening step.
- Stripe payment confirmation is webhook-driven; a successful browser redirect alone does not confirm a booking.
- The current test suite contains a context-load smoke test, not comprehensive integration or concurrency coverage.

---

## License

This project is licensed under the [MIT License](LICENSE).
