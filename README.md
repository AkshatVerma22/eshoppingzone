# EShoppingZone - Enterprise Microservices E-Commerce Platform

A comprehensive microservices-based e-commerce backend built with **Spring Boot 3** and **Spring Cloud**.

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    Client (Web / Mobile / API)                   │
└───────────────────────────────┬─────────────────────────────────┘
                                │
┌───────────────────────────────▼─────────────────────────────────┐
│                         API Gateway                              │
│                         (Port: 8080)                             │
└───────────────────────────────┬─────────────────────────────────┘
                                │
        ┌───────────────────────┼───────────────────────┐
        │                       │                       │
┌───────▼───────┐   ┌───────────▼───────────┐   ┌──────▼──────┐
│ User Service  │   │   Product Service     │   │Cart Service │
│  (Port: 8081) │   │     (Port: 8082)      │   │(Port: 8083) │
└───────────────┘   └───────────────────────┘   └─────────────┘
        │
┌───────▼───────┐   ┌───────────────────────┐   ┌─────────────┐
│ Order Service │◄──│   Payment Service     │──►│   Stripe    │
│  (Port: 8084) │   │     (Port: 8085)      │   │             │
└───────┬───────┘   └───────────┬───────────┘   └─────────────┘
        │                       │
        └───────────┬───────────┘
                    │
            ┌───────▼───────┐
            │   RabbitMQ    │
            │  (Port: 5672) │
            └───────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                    Discovery Server (Eureka)                     │
│                         (Port: 8761)                             │
└─────────────────────────────────────────────────────────────────┘
```

## 🚀 Services Overview

| Service | Port | Description |
|---------|------|-------------|
| Discovery Server | 8761 | Eureka Service Registry |
| API Gateway | 8080 | Single entry point, JWT validation, routing |
| User Service | 8081 | Authentication, registration, JWT, RBAC |
| Product Service | 8082 | Product catalog, inventory management |
| Cart Service | 8083 | Shopping cart management |
| Order Service | 8084 | Order processing, status tracking |
| Payment Service | 8085 | Stripe integration, webhooks |
| Wallet Service | 8086 | Digital wallet, transactions |

## 🛠️ Technology Stack

- **Java 17**
- **Spring Boot 3.2.3**
- **Spring Cloud 2023.0.0**
- **Spring Security + JWT**
- **Spring Data JPA**
- **MySQL 8.0**
- **RabbitMQ**
- **Stripe Payment Gateway**
- **Docker & Docker Compose**
- **Swagger/OpenAPI**

## 📋 Prerequisites

- **Java 17+** (JDK 17 or 21 recommended)
- **MySQL 8.0+**
- **Maven 3.8+** (optional — project includes **Maven Wrapper**)
- RabbitMQ 3.x (for async events; optional for basic run)
- Docker & Docker Compose (optional, for containerized deployment)
- Stripe Account (optional, for payments)

## 📦 Installation & Running

**👉 Full step-by-step setup (JAVA_HOME, MySQL, databases, env vars, first run): [INSTALLATION.md](INSTALLATION.md)**

### Quick start (after prerequisites)

1. **Create MySQL databases** (once): run `init-databases.sql` or use `.\run-init-databases.ps1` (Windows).
2. **Set MySQL password** (if not `root`):  
   `$env:SPRING_DATASOURCE_PASSWORD = "YOUR_MYSQL_PASSWORD"` (Windows) or `export SPRING_DATASOURCE_PASSWORD=...` (macOS/Linux).
3. **Build:** `.\mvnw.cmd clean install -DskipTests` (Windows) or `./mvnw clean install -DskipTests` (macOS/Linux).
4. **Start in order** (each in its own terminal):
   - Discovery Server: `.\mvnw.cmd -pl discovery-server spring-boot:run`
   - API Gateway: `.\mvnw.cmd -pl api-gateway spring-boot:run`
   - User Service: `.\mvnw.cmd -pl user-service spring-boot:run` (set `SPRING_DATASOURCE_PASSWORD` first)
   - Product Service: `.\mvnw.cmd -pl product-service spring-boot:run`
   - Others as needed: cart, order, payment, wallet.

## 🏃 Running the Application

### Option 1: Local Development (Maven Wrapper)

From the **project root**:

```powershell
# Windows - Terminal 1
.\mvnw.cmd -pl discovery-server spring-boot:run

# Terminal 2
.\mvnw.cmd -pl api-gateway spring-boot:run

# Terminal 3 (set MySQL password first)
$env:SPRING_DATASOURCE_PASSWORD = "your_mysql_password"
.\mvnw.cmd -pl user-service spring-boot:run

# Terminal 4
.\mvnw.cmd -pl product-service spring-boot:run
```

```bash
# macOS / Linux - same with ./mvnw and export SPRING_DATASOURCE_PASSWORD=...
./mvnw -pl discovery-server spring-boot:run
```

See [INSTALLATION.md](INSTALLATION.md) for full details.

### Option 2: Docker Compose

```bash
# Build and start all services
docker-compose up --build

# Or run in detached mode
docker-compose up -d --build

# View logs
docker-compose logs -f

# Stop all services
docker-compose down
```

## 📡 API Endpoints

### User Service
```
POST /api/users/register     - Register new user
POST /api/users/login        - User login
GET  /api/users/profile      - Get user profile
PUT  /api/users/profile      - Update profile
GET  /api/users              - Get all users (Admin)
```

### Product Service
```
GET  /api/products           - Get all products (Public)
GET  /api/products/{id}      - Get product by ID (Public)
POST /api/products           - Create product (Merchant)
PUT  /api/products/{id}      - Update product (Merchant)
DELETE /api/products/{id}    - Delete product (Merchant)
GET  /api/products/search    - Search products
```

### Cart Service
```
GET  /api/cart               - Get cart (Customer)
POST /api/cart               - Add to cart (Customer)
PUT  /api/cart/{productId}   - Update quantity (Customer)
DELETE /api/cart/{productId} - Remove from cart (Customer)
DELETE /api/cart             - Clear cart (Customer)
```

### Order Service
```
POST /api/orders             - Create order (Customer)
GET  /api/orders             - Get my orders (Customer)
GET  /api/orders/{id}        - Get order by ID
GET  /api/orders/all         - Get all orders (Admin/Merchant)
PUT  /api/orders/{id}/status - Update status (Admin/Merchant)
```

### Payment Service
```
POST /api/payments/create    - Create payment (Customer)
GET  /api/payments/order/{orderId} - Get payment status
POST /api/payments/webhook   - Stripe webhook
```

### Wallet Service
```
GET  /api/wallet             - Get wallet balance (Customer)
POST /api/wallet/topup       - Add funds (Customer)
GET  /api/wallet/transactions - Transaction history (Customer)
```

## 🔐 Roles & Permissions

| Role | Permissions |
|------|-------------|
| CUSTOMER | Browse products, manage cart, place orders, make payments |
| MERCHANT | Create/update products, view orders |
| ADMIN | Manage users, view all orders |

## 🔑 JWT Authentication

Include the JWT token in the Authorization header:
```
Authorization: Bearer <token>
```

JWT Payload:
```json
{
  "sub": "user@email.com",
  "role": "ROLE_CUSTOMER",
  "iat": 1234567890,
  "exp": 1234567890
}
```

## 📝 Swagger Documentation

Access Swagger UI for each service:
- User Service: http://localhost:8081/swagger-ui.html
- Product Service: http://localhost:8082/swagger-ui.html
- Cart Service: http://localhost:8083/swagger-ui.html
- Order Service: http://localhost:8084/swagger-ui.html
- Payment Service: http://localhost:8085/swagger-ui.html
- Wallet Service: http://localhost:8086/swagger-ui.html

## ⚙️ Configuration

### Stripe Setup
Update `payment-service/src/main/resources/application.yml`:
```yaml
stripe:
  api-key: sk_test_your_stripe_secret_key
  webhook-secret: whsec_your_webhook_secret
```

### Database Configuration
Each service connects to its own database:
- user_db
- product_db
- cart_db
- order_db
- payment_db
- wallet_db

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run tests for specific service
cd user-service && mvn test
```

## 📊 Monitoring

- **Eureka Dashboard**: http://localhost:8761
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)

## 🔄 Message Queue Events

### Order Created Event
```
Order Service → RabbitMQ → Payment Service
```

### Payment Completed Event
```
Payment Service → RabbitMQ → Order Service
```

## 📂 Project Structure

```
eshoppingzone/
├── discovery-server/
├── api-gateway/
├── user-service/
├── product-service/
├── cart-service/
├── order-service/
├── payment-service/
├── wallet-service/
├── docker-compose.yml
├── init-databases.sql
├── pom.xml
└── README.md
```

## 📤 Push to GitHub

If you have a new or existing GitHub repository:

```bash
# From project root (first time only)
git init
git add .
git commit -m "Initial commit: EShoppingZone microservices"

# Add your GitHub repo as remote (replace with your repo URL)
git remote add origin https://github.com/YOUR_USERNAME/eshoppingzone.git

# Push (main branch)
git branch -M main
git push -u origin main
```

For an existing repo that already has commits:

```bash
git remote add origin https://github.com/YOUR_USERNAME/eshoppingzone.git
git branch -M main
git push -u origin main
```

Anyone cloning the repo can follow [INSTALLATION.md](INSTALLATION.md) to set up and run the project.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License.

