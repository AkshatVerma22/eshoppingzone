# EShoppingZone — Installation Guide

This guide helps you set up and run the project on your machine (Windows, macOS, or Linux).

---

## 1. Prerequisites

| Requirement | Version | Notes |
|-------------|---------|--------|
| **Java (JDK)** | 17 or 21 | Project uses Java 17; JDK 21 works. JDK 25 may need Lombok fixes in other services. |
| **MySQL** | 8.0+ | For all service databases. |
| **Maven** | 3.8+ (optional) | Project includes **Maven Wrapper** (`mvnw` / `mvnw.cmd`), so Maven is optional. |
| **Git** | Any | For cloning the repository. |

---

## 2. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/eshoppingzone.git
cd eshoppingzone
```

Replace `YOUR_USERNAME` with your GitHub username or organization.

---

## 3. Set Up Java (JAVA_HOME)

The build and run scripts need **JAVA_HOME** pointing to your JDK.

### Windows (PowerShell — current session only)

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
```

Adjust the path if your JDK is elsewhere (e.g. `Eclipse Adoptium\jdk-17`).

### Windows (permanent)

1. Press **Win + R**, type `sysdm.cpl`, Enter.
2. **Advanced** → **Environment Variables**.
3. Under **User variables** or **System variables**, add or edit:
   - **Variable name:** `JAVA_HOME`
   - **Variable value:** path to your JDK folder (e.g. `C:\Program Files\Java\jdk-17`).
4. Ensure **Path** includes `%JAVA_HOME%\bin` (or add it).
5. Restart the terminal (or IDE).

### macOS / Linux

Add to `~/.bashrc` or `~/.zshrc`:

```bash
export JAVA_HOME=/path/to/jdk-17
export PATH=$JAVA_HOME/bin:$PATH
```

Then run `source ~/.bashrc` (or `~/.zshrc`).

---

## 4. Set Up MySQL

### 4.1 Install MySQL

- **Windows:** [MySQL Installer for Windows](https://dev.mysql.com/downloads/installer/)
- **macOS:** `brew install mysql` then `brew services start mysql`
- **Linux:** Use your package manager (e.g. `apt install mysql-server`)

During installation, set a **root** password and remember it.

### 4.2 Create Databases

From the **project root**, run the init script once (use your MySQL root password):

**Windows (PowerShell):**

```powershell
.\run-init-databases.ps1
```

When prompted, enter your MySQL root password.

**Or manually (any OS):**

```bash
mysql -u root -p < init-databases.sql
```

This creates: `user_db`, `product_db`, `cart_db`, `order_db`, `payment_db`, `wallet_db`.

---

## 5. Configure Database Password

Services connect to MySQL as user **root**. If your root password is not `root`, set it via environment variable so you don’t put it in config files.

### Windows (PowerShell — current session)

```powershell
$env:SPRING_DATASOURCE_PASSWORD = "YOUR_MYSQL_ROOT_PASSWORD"
```

### macOS / Linux

```bash
export SPRING_DATASOURCE_PASSWORD=YOUR_MYSQL_ROOT_PASSWORD
```

Use the same value whenever you start User Service, Product Service, Cart, Order, Payment, or Wallet.

---

## 6. Build the Project

From the **project root**:

**With Maven Wrapper (recommended — no Maven install needed):**

```powershell
# Windows
.\mvnw.cmd clean install -DskipTests
```

```bash
# macOS / Linux
./mvnw clean install -DskipTests
```

**With Maven installed globally:**

```bash
mvn clean install -DskipTests
```

The first run may take several minutes while dependencies are downloaded.

---

## 7. Run the Services

Start services **in order**, each in its own terminal. Keep **Discovery Server** and **API Gateway** running; start others as needed.

### Terminal 1 — Discovery Server (required first)

```powershell
# Windows
cd "e:\path\to\eshoppingzone"
.\mvnw.cmd -pl discovery-server spring-boot:run
```

```bash
# macOS / Linux
./mvnw -pl discovery-server spring-boot:run
```

Wait until it’s up, then open: **http://localhost:8761** (Eureka dashboard).

---

### Terminal 2 — API Gateway (required for single entry point)

```powershell
.\mvnw.cmd -pl api-gateway spring-boot:run
```

Runs on **http://localhost:8080**. All client requests can go through this port.

---

### Terminal 3 — User Service (for auth and JWT)

```powershell
$env:SPRING_DATASOURCE_PASSWORD = "YOUR_MYSQL_PASSWORD"   # Windows, if not set
.\mvnw.cmd -pl user-service spring-boot:run
```

- Service: **http://localhost:8081**
- Swagger: **http://localhost:8081/swagger-ui.html**
- Via gateway: **http://localhost:8080/api/users/...**

---

### Terminal 4 — Product Service

```powershell
$env:SPRING_DATASOURCE_PASSWORD = "YOUR_MYSQL_PASSWORD"
.\mvnw.cmd -pl product-service spring-boot:run
```

- Service: **http://localhost:8082**
- Swagger: **http://localhost:8082/swagger-ui.html**
- Via gateway: **http://localhost:8080/api/products/...**

---

### Optional — Cart, Order, Payment, Wallet

Same pattern; set `SPRING_DATASOURCE_PASSWORD` if needed, then:

```powershell
.\mvnw.cmd -pl cart-service spring-boot:run      # port 8083
.\mvnw.cmd -pl order-service spring-boot:run    # port 8084
.\mvnw.cmd -pl payment-service spring-boot:run  # port 8085
.\mvnw.cmd -pl wallet-service spring-boot:run   # port 8086
```

---

## 8. Quick Test

1. **Eureka:** http://localhost:8761 — registered instances should appear.
2. **User Service — Register:**  
   `POST http://localhost:8080/api/users/register`  
   Body (JSON): `{"email":"test@example.com","password":"test123","firstName":"Test","lastName":"User"}`
3. **User Service — Login:**  
   `POST http://localhost:8080/api/users/login`  
   Body: `{"email":"test@example.com","password":"test123"}`  
   Copy the **token** from the response.
4. **Profile:**  
   `GET http://localhost:8080/api/users/profile`  
   Header: `Authorization: Bearer <token>`
5. **Products (no auth):**  
   `GET http://localhost:8080/api/products` or `http://localhost:8082/api/products`

---

## 9. Swagger UI

| Service        | Swagger URL |
|----------------|-------------|
| User Service  | http://localhost:8081/swagger-ui.html |
| Product Service | http://localhost:8082/swagger-ui.html |
| Cart Service  | http://localhost:8083/swagger-ui.html |
| Order Service | http://localhost:8084/swagger-ui.html |
| Payment Service | http://localhost:8085/swagger-ui.html |
| Wallet Service | http://localhost:8086/swagger-ui.html |

For protected endpoints, use **Authorize** and paste your JWT (from login/register).

---

## 10. Troubleshooting

| Issue | What to do |
|-------|------------|
| `JAVA_HOME not found` | Set `JAVA_HOME` (see section 3). In an already-open terminal, set it in that session and run the command again. |
| `mvn not recognized` | Use the wrapper: `.\mvnw.cmd` (Windows) or `./mvnw` (macOS/Linux). |
| `Access denied for user 'root'@'localhost'` | Set `SPRING_DATASOURCE_PASSWORD` to your MySQL root password before starting the service (see section 5). |
| `Connection refused` to MySQL | Start MySQL (e.g. Windows: `services.msc` → start MySQL; macOS: `brew services start mysql`). |
| 403 on GET /api/products | Restart Product Service after pulling latest code; GET /api/products is public. |
| Compilation errors (Lombok) | Project has been adjusted for JDK 17/21; User and Product services use plain Java (no Lombok) for compatibility. |

---

## 11. Optional: RabbitMQ and Stripe

- **RabbitMQ:** Required for async events (e.g. Order → Payment). Install and run RabbitMQ, then set connection details in the relevant services’ `application.yml`.
- **Stripe:** For payments, set Stripe keys and webhook secret in `payment-service/src/main/resources/application.yml`.

See the main [README.md](README.md) and [eshoppingzone_architecture_updated.md](eshoppingzone_architecture_updated.md) for architecture and configuration details.
