# EShoppingZone -- Enterprise Microservices Architecture (Spring Boot)

## Overview

EShoppingZone is a microservices-based e‑commerce backend built using
**Spring Boot and Spring Cloud**. The platform supports customers and
merchants with secure authentication, role‑based access, and online
payments using Stripe.

Architecture goals: - Scalability - Security - Loose coupling -
Event-driven processing - Independent deployment of services

------------------------------------------------------------------------

# 1. High Level Architecture

    Client (Web / Mobile / Postman)
               |
            API Gateway
               |
     -------------------------------------------------
     |        |         |        |        |           |
    User   Product     Cart    Order   Payment     Wallet
    Service Service   Service  Service  Service    Service
                                        |
                                      Stripe
                                        |
                                     Webhook
                                        |
                                     RabbitMQ

------------------------------------------------------------------------

# 2. Technology Stack

## Backend

-   Java 17
-   Spring Boot 3
-   Spring Cloud

## Infrastructure

-   Eureka Discovery Server
-   Spring Cloud Gateway
-   RabbitMQ
-   Docker (optional)

## Security

-   Spring Security
-   JWT Authentication
-   Role Based Access Control

## Databases

-   MySQL
-   MongoDB (optional)

## API Documentation

-   Swagger OpenAPI

## Logging

-   SLF4J
-   Logback

## Testing

-   JUnit
-   Mockito

## Payment Gateway

-   Stripe

------------------------------------------------------------------------

# 3. Microservices

## Discovery Server

Service registry where all microservices register themselves.

## API Gateway

Single entry point for all requests.

Responsibilities: - Request routing - JWT validation - Rate limiting -
Load balancing

------------------------------------------------------------------------

## User Service

Responsibilities - User registration - Login - JWT generation - Role
management - Profile updates

Database user_db

Example APIs

POST /api/users/register POST /api/users/login GET /api/users/profile

------------------------------------------------------------------------

## Product Service

Responsibilities - Product catalog management - Merchant inventory
management

Database product_db

Example APIs

GET /api/products POST /api/products PUT /api/products/{id}

Access Rules

GET products → Public\
POST product → MERCHANT

------------------------------------------------------------------------

## Cart Service

Responsibilities - Add item to cart - Remove item - Update quantity

Database cart_db

Example APIs

POST /api/cart DELETE /api/cart/{productId}

Access CUSTOMER

------------------------------------------------------------------------

## Order Service

Responsibilities - Place orders - Track order status - Order history

Database order_db

Example APIs

POST /api/orders GET /api/orders

------------------------------------------------------------------------

## Payment Service

Handles online payments using Stripe.

Responsibilities - Create Stripe payment session - Track payment
status - Handle Stripe webhooks

Database payment_db

Example APIs

POST /api/payments/create POST /api/payments/webhook GET
/api/payments/{orderId}

------------------------------------------------------------------------

## Wallet Service (Optional)

Responsibilities - Wallet balance - Internal payment method -
Transaction history

Database wallet_db

------------------------------------------------------------------------

# 4. Role Based Access Control

Roles

ROLE_CUSTOMER\
ROLE_MERCHANT\
ROLE_ADMIN

Permissions

CUSTOMER - browse products - add to cart - place orders - make payment

MERCHANT - create product - update product - view orders

ADMIN - manage users - view all orders

Example Controller Protection

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/cart")

------------------------------------------------------------------------

# 5. JWT Authentication Flow

1 Client sends login request\
2 User Service verifies credentials\
3 JWT token generated\
4 Client stores token\
5 Token sent with every request\
6 API Gateway validates token\
7 Request forwarded to microservices

Header Example

Authorization: Bearer `<token>`{=html}

JWT Payload Example

    {
      "sub": "user@email.com",
      "role": "ROLE_CUSTOMER"
    }

------------------------------------------------------------------------

# 6. Stripe Payment Flow

1 Customer places order 2 Order status = PENDING_PAYMENT 3 Payment
Service creates Stripe PaymentIntent 4 Client completes payment 5 Stripe
sends webhook event 6 Payment Service updates payment status 7 Order
Service updates order status

Event Types

payment_intent.succeeded payment_intent.payment_failed

------------------------------------------------------------------------

# 7. RabbitMQ Event Flow

Used for asynchronous communication.

Example

Order Created Event

    Order Service
          |
    Publish Event
          |
    RabbitMQ Exchange
          |
    Payment Service
          |
    Process Payment
          |
    Update Order Status

Benefits

-   decoupled services
-   fault tolerance
-   async processing

------------------------------------------------------------------------

# 8. Database Per Service Pattern

Each microservice owns its database.

User Service → user_db\
Product Service → product_db\
Cart Service → cart_db\
Order Service → order_db\
Payment Service → payment_db

Advantages

-   loose coupling
-   independent scaling
-   service isolation

------------------------------------------------------------------------

# 9. Folder Structure Example

Example product-service

    product-service
    │
    ├── controller
    ├── service
    ├── repository
    ├── entity
    ├── dto
    ├── exception
    ├── config
    └── util

------------------------------------------------------------------------

# 10. Logging Strategy

Use SLF4J.

Levels

INFO -- business events\
DEBUG -- debugging\
ERROR -- failures

Example

    log.info("Product created successfully");

------------------------------------------------------------------------

# 11. Global Exception Handling

Standard response

    {
      "timestamp": "",
      "status": 404,
      "error": "Product Not Found",
      "path": "/api/products/10"
    }

Implemented using @ControllerAdvice.

------------------------------------------------------------------------

# 12. Unit Testing Strategy

Test layers

Controller Tests\
Service Tests\
Repository Tests

Tools

JUnit\
Mockito

------------------------------------------------------------------------

# 13. Deployment Architecture

Recommended Docker setup

    Docker Containers
    │
    ├── Discovery Server
    ├── API Gateway
    ├── User Service
    ├── Product Service
    ├── Cart Service
    ├── Order Service
    ├── Payment Service
    ├── Wallet Service
    │
    ├── RabbitMQ
    └── MySQL

------------------------------------------------------------------------

# 14. CI/CD Pipeline

Typical stages

1 Code Commit\
2 Build using Maven\
3 Run Unit Tests\
4 Build Docker Images\
5 Deploy to Server

Tools

GitHub Actions\
Jenkins

------------------------------------------------------------------------

# 15. Recommended Development Order

1 Discovery Server\
2 API Gateway\
3 User Service + JWT + RBAC\
4 Product Service\
5 Cart Service\
6 Order Service\
7 Payment Service (Stripe)\
8 RabbitMQ Integration\
9 Swagger Documentation\
10 Global Exception Handling\
11 Unit Testing\
12 Docker Deployment

------------------------------------------------------------------------

# 16. Estimated Project Size

6 Microservices\
40+ REST APIs\
20+ Entities\
100+ Classes

------------------------------------------------------------------------

# 17. Future Enhancements

-   Redis caching
-   Distributed tracing (Zipkin)
-   Config Server
-   Kubernetes deployment
-   Circuit Breakers (Resilience4j)
