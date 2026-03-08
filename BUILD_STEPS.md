# EShoppingZone — Build Steps (Step by Step)

This guide walks through building the project in the recommended order, with an explanation for each step.

---

## Prerequisites: Ensure MySQL is Running

User Service, Product Service, Cart, Order, Payment, and Wallet all use **MySQL**. Do this before running any of them.

### 1. Check if MySQL is running (Windows)

**Option A — Services (recommended)**  
1. Press `Win + R`, type `services.msc`, Enter.  
2. Find a service named **MySQL** or **MySQL80** / **MySQL57** (version number may vary).  
3. **Status** should be **Running**. If it says **Stopped**, right‑click → **Start**.

**Option B — PowerShell**
```powershell
Get-Service -Name "*mysql*"
```
If you see a service like `MySQL80` with `Status : Stopped`, start it:
```powershell
Start-Service MySQL80
```
(Use the exact name from the list if different, e.g. `MySQL57` or `MySQL`.)

**Option C — Test connection**  
If `mysql` is in your PATH (e.g. after installing MySQL installer):
```powershell
mysql -u root -p -e "SELECT 1"
```
Enter your root password. If the command succeeds, MySQL is running.

### 2. Create the databases

From a MySQL client (MySQL Workbench, command line, or any SQL tool), run the project’s script once:

```bash
mysql -u root -p < init-databases.sql
```

Or open `init-databases.sql` and run its contents. It creates `user_db`, `product_db`, `cart_db`, `order_db`, `payment_db`, `wallet_db`.

**Note:** Some `application.yml` files use `createDatabaseIfNotExist=true` in the JDBC URL, so the app can create the database on first run if the MySQL user has permission. You still need MySQL server running.

### 3. If MySQL is not installed

- **Download:** [MySQL Community Server](https://dev.mysql.com/downloads/mysql/) or [MySQL Installer for Windows](https://dev.mysql.com/downloads/installer/).  
- Install, set a **root** password, and (if offered) configure MySQL as a Windows service so it starts automatically.  
- Then run `init-databases.sql` as above and ensure the username/password in each service’s `application.yml` match (e.g. `root` / `root` as in the project).

---

## Step 1: Discovery Server (Eureka)

### What it is
The **Discovery Server** is the **service registry** for the whole system. In a microservices architecture, services don’t hard-code each other’s URLs. Instead they:
1. **Register** with the Discovery Server on startup (e.g. “User Service is at `http://localhost:8081`”).
2. **Discover** other services by name (e.g. “Where is `user-service`?”) and get the actual URL.

So the Discovery Server is the “phone book” that all other services use to find each other. It must be started **first**, because the API Gateway and all microservices depend on it.

### What we have in the project

- **`discovery-server/pom.xml`**  
  Declares the dependency `spring-cloud-starter-netflix-eureka-server`. No database or business logic—only the Eureka server.

- **`DiscoveryServerApplication.java`**  
  - `@SpringBootApplication` — standard Spring Boot entry point.  
  - `@EnableEurekaServer` — turns this app into a Eureka server (registry).  
  So this single class is enough to run the registry.

- **`application.yml`**  
  - `server.port: 8761` — default Eureka port.  
  - `register-with-eureka: false` and `fetch-registry: false` — this instance does not register itself with another Eureka (we have only one server).  
  - `enable-self-preservation: false` — in development, we don’t want Eureka to keep “expired” instances; useful when stopping/starting services often.

### How to run

**Prerequisites:** `JAVA_HOME` must point to your JDK 17 installation (e.g. `C:\Program Files\Java\jdk-17`).

From the project root (where the parent `pom.xml` is), use the **Maven Wrapper** (no need to install Maven):

```powershell
.\mvnw.cmd -pl discovery-server spring-boot:run
```

Or with Maven installed globally:

```powershell
mvn -pl discovery-server spring-boot:run
```

Then open: **http://localhost:8761**  
You should see the Eureka dashboard (possibly with “No instances available” until other services register).

### Summary

| Item        | Purpose                                      |
|------------|-----------------------------------------------|
| Eureka     | Service registry (who is running and where)  |
| Port 8761  | Default Eureka UI and API                     |
| Start first | All other services need it to register/find each other |

---

## Step 2: API Gateway

### What it is
The **API Gateway** is the **single entry point** for all client requests. Instead of clients calling each microservice by port (e.g. user-service:8081, product-service:8082), they call the gateway on one port (e.g. **8080**). The gateway then:

1. **Routes** the request to the correct service based on the URL path (e.g. `/api/users/**` → user-service).
2. **Validates JWT** for protected routes (except login/register) and returns 401 if the token is missing or invalid.
3. **Load balances** when multiple instances of a service are registered (using Eureka and `lb://service-name`).
4. Optionally can add rate limiting, logging, etc.

So the gateway hides the internal topology and centralizes security (JWT check) and routing.

### What we have in the project

- **`api-gateway/pom.xml`**  
  - `spring-cloud-starter-gateway` — reactive gateway (not Spring MVC).  
  - `spring-cloud-starter-netflix-eureka-client` — so the gateway can resolve `lb://user-service` etc. from the Discovery Server.  
  - `jjwt-*` — to validate JWT with the same secret as User Service.

- **`ApiGatewayApplication.java`**  
  - `@EnableDiscoveryClient` — registers with Eureka and uses it to find services.

- **`application.yml`**  
  - **Port 8080** — clients talk to the gateway on this port.  
  - **Routes** — each path pattern maps to a service:
    - `/api/users/**` → `lb://user-service`
    - `/api/products/**` → `lb://product-service`
    - `/api/cart/**` → `lb://cart-service`
    - `/api/orders/**` → `lb://order-service`
    - `/api/payments/**` → `lb://payment-service`
    - `/api/wallet/**` → `lb://wallet-service`
  - **Eureka** — `defaultZone: http://localhost:8761/eureka/` so the gateway finds services.  
  - **jwt.secret** — must match User Service so tokens issued by User Service are valid here.

- **`JwtUtil.java`**  
  - Uses the same Base64 secret and HMAC as User Service.  
  - `isValid(token)` — parses and verifies signature/expiry.  
  - `extractUsername(token)`, `extractRole(token)` — for forwarding to downstream.

- **`JwtAuthenticationFilter.java`** (GlobalFilter)  
  - **Public paths** — `/api/users/register`, `/api/users/login` are not checked for JWT.  
  - For all other requests: requires `Authorization: Bearer <token>`, validates with `JwtUtil`, returns 401 if invalid.  
  - On success: adds headers `X-User-Email` and `X-User-Role` so downstream services know who is calling.

### How to run

Start **Discovery Server first** (Step 1), then:

```powershell
.\mvnw.cmd -pl api-gateway spring-boot:run
```

Gateway will be on **http://localhost:8080**. Example: `http://localhost:8080/api/users/login` is forwarded to user-service.

### Summary

| Item           | Purpose                                              |
|----------------|------------------------------------------------------|
| Port 8080      | Single entry for all API calls                       |
| Routes         | Path-based routing to microservices via Eureka       |
| JWT validation | Protects all routes except register/login            |
| X-User-*       | Forwards authenticated user/role to services         |

---

## Step 3: User Service + JWT + RBAC

### What it is
The **User Service** handles identity and access: registration, login, JWT issuance, and role-based access. It is the **source of truth** for users and the **only service** that issues JWTs. Other services (and the API Gateway) only validate tokens using the shared secret.

- **User registration** — Create account (email, password, name, optional role; default `ROLE_CUSTOMER`).
- **Login** — Validate credentials and return a JWT.
- **JWT** — Signed token containing `sub` (email) and `role`; used by the gateway and other services to know who is calling.
- **RBAC** — Three roles: `ROLE_CUSTOMER`, `ROLE_MERCHANT`, `ROLE_ADMIN`. Method-level security (`@PreAuthorize`) restricts who can call which API (e.g. only ADMIN can list all users).

### What we have in the project

- **`user-service/pom.xml`**  
  - `spring-boot-starter-web`, `data-jpa`, `security`, `validation`  
  - `eureka-client` — registers as `user-service` so the gateway can route `/api/users/**` here  
  - `mysql-connector-j` — database `user_db`  
  - `jjwt-*` — create and sign JWTs  
  - `springdoc-openapi` — Swagger UI at `/swagger-ui.html`

- **`User` entity**  
  - Fields: email, password (BCrypt), firstName, lastName, phone, address, **role** (enum), active, createdAt, updatedAt.  
  - Stored in MySQL table `users`.

- **`Role` enum**  
  - `ROLE_CUSTOMER`, `ROLE_MERCHANT`, `ROLE_ADMIN`.

- **`SecurityConfig`**  
  - **Public:** `/api/users/register`, `/api/users/login`, Swagger paths.  
  - **Authenticated:** all other `/api/users/**` require a valid JWT.  
  - **Stateless:** no server-side session; every request is validated via JWT.  
  - **JwtAuthenticationFilter** runs before Spring Security’s username/password filter; it reads `Authorization: Bearer <token>`, validates it, loads the user, and sets `SecurityContext`.  
  - **PasswordEncoder:** BCrypt.  
  - **@EnableMethodSecurity** — enables `@PreAuthorize("hasRole('ADMIN')")` etc.

- **`JwtService`**  
  - **Secret:** from `jwt.secret` (Base64), must match the API Gateway and any other service that validates tokens.  
  - **generateToken(email, role)** — builds JWT with `sub=email`, claim `role`, and expiration.  
  - **extractUsername**, **extractRole**, **isTokenValid** — used by the filter and by other services if they parse the token.

- **`JwtAuthenticationFilter`** (in user-service)  
  - Reads `Authorization: Bearer <token>`.  
  - Extracts email from token, loads `UserDetails` via `CustomUserDetailsService`, validates token.  
  - Sets `UsernamePasswordAuthenticationToken` in `SecurityContextHolder` so controllers see `Authentication` (e.g. `authentication.getName()` = email).

- **`CustomUserDetailsService`**  
  - Implements `UserDetailsService`; loads user by **email** from DB and returns `UserDetails` with authorities = role (e.g. `ROLE_CUSTOMER`).

- **`UserController`**  
  - `POST /api/users/register` — public; returns JWT in body.  
  - `POST /api/users/login` — public; returns JWT.  
  - `GET /api/users/profile` — authenticated; returns current user profile.  
  - `PUT /api/users/profile` — authenticated; updates profile.  
  - `GET /api/users` — **@PreAuthorize("hasRole('ADMIN')")**; list all users.

- **`UserServiceImpl`**  
  - Register: check email not exists, BCrypt encode password, save user, generate JWT, return `AuthResponse`.  
  - Login: `AuthenticationManager.authenticate(email, password)`, then generate JWT and return.  
  - Profile: get/update by email from `Authentication`.  
  - getAllUsers: only called when security allows (ADMIN).

- **Database**  
  - MySQL `user_db` (create via `init-databases.sql` or `createDatabaseIfNotExist=true` in `application.yml`).

### JWT flow (summary)
1. Client calls `POST /api/users/login` with email/password.  
2. User Service validates credentials, generates JWT (signed with `jwt.secret`), returns token in response.  
3. Client sends `Authorization: Bearer <token>` on every later request.  
4. API Gateway (and optionally user-service filter) validates token and forwards request; user-service uses token to set `SecurityContext` for profile/admin APIs.

### RBAC (summary)
- **CUSTOMER** — register, login, profile; used by Cart, Order, Payment.  
- **MERCHANT** — same as customer plus Product create/update (in Product Service).  
- **ADMIN** — e.g. GET all users in User Service; can be extended elsewhere.

### How to run

1. **MySQL** running with `user_db` (or let the app create it if URL has `createDatabaseIfNotExist=true`).  
2. **Discovery Server** running (Step 1).  
3. From project root:

```powershell
.\mvnw.cmd -pl user-service spring-boot:run
```

Service runs on **port 8081**. Via gateway: `http://localhost:8080/api/users/register`, `http://localhost:8080/api/users/login`.  
Direct Swagger: `http://localhost:8081/swagger-ui.html`.

### Summary

| Item            | Purpose                                      |
|-----------------|----------------------------------------------|
| Port 8081       | User Service (also reachable via gateway)    |
| user_db         | MySQL database for users                     |
| JWT             | Issued here; validated at gateway & services |
| RBAC            | ROLE_CUSTOMER, MERCHANT, ADMIN; @PreAuthorize|

---

*Next: Step 4 — Product Service*
