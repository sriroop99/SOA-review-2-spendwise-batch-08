# SpendWise (PS033) — Corporate Financial Expense Analytics & Budget Reconciliation System
## Hackathon Review 1: Comprehensive Specification & Architecture Documentation
**Course:** 24SDCS03R — SOA Programming and Microservices  
**Cluster:** 1 | **Project ID:** PS033  
**Technology Stack:** Java 17, Spring Boot, Spring Cloud Gateway, Netflix Eureka Server, Spring Security, JWT, Spring Data JPA, PostgreSQL, Maven  

---

## SECTION 1: PROBLEM ANALYSIS AND REQUIREMENT SPECIFICATION (10 MARKS)

### 1.1 Problem Statement
Modern corporate enterprises encounter severe operational friction, unauthorized budget overruns, and administrative delays resulting from decentralized, manual, and uncoordinated employee expense management processes. The absence of an automated, real-time reconciliation platform with centralized visibility leads to compliance risks, delayed employee reimbursements, inaccurate financial forecasting, and vulnerability to duplicate claims. SpendWise solves this enterprise problem by providing a service-oriented, cloud-native microservices platform for real-time corporate expense submission, categorization, policy verification, cross-service budget reconciliation, and executive analytics.

### 1.2 Background of the Problem
In traditional enterprises, expense tracking is handled through fragmented channels such as physical paper receipts, disjointed spreadsheets, and isolated departmental accounting software. As companies scale across multiple business units and geographic locations, finance teams face insurmountable burdens during monthly book closing:
- Receipts are submitted weeks after transactions occur.
- Categorization is inconsistent across departments.
- Budget allocations are tracked statically in spreadsheets that do not reflect pending or submitted employee claims.
- Management lacks a centralized single-source-of-truth dashboard to monitor burn rate and department variance in real time.

### 1.3 Existing System
The existing enterprise landscape predominantly relies on:
1. **Manual Spreadsheet Processing:** Employees fill out monthly Microsoft Excel or Google Sheets expense forms and attach scanned receipts.
2. **Monolithic Legacy ERP Software:** Older enterprise accounting systems where all business logic (auth, expenses, reports, auditing) runs in a single tightly coupled deployable monolith, making updates risky, slow, and expensive.
3. **Email-Based Approval Chains:** Line managers approve expense claims via informal email exchanges with no immutable audit trail.

### 1.4 Limitations of the Existing System
- **Single Point of Failure (SPOF):** In monolithic ERPs, an outage in reporting crashes expense submissions.
- **Data Inconsistencies:** Spreadsheets lack ACID transactional guarantees and allow duplicate or malformed entries.
- **Zero Real-Time Budget Control:** Managers discover budget overruns only after month-end accounting reconciliations, when it is already too late to enforce corrective actions.
- **Poor Scalability:** Monolithic systems cannot scale individual high-traffic endpoints (such as expense submissions during end-of-quarter) independently from read-heavy reporting services.
- **Weak Security & Authentication:** Lack of standardized, stateless JSON Web Token (JWT) role-based access control creates severe data leak vulnerabilities.

### 1.5 Proposed System: SpendWise
SpendWise replaces legacy monoliths with a **resilient, decoupled, Service-Oriented Architecture (SOA) powered by Spring Boot and Spring Cloud microservices**:
- **Single Gateway Entry:** All client traffic enters through a Spring Cloud API Gateway that handles path routing, load balancing, and cross-cutting security.
- **Dynamic Service Registry:** Netflix Eureka Server acts as a central registry where microservices automatically register on startup and monitor health through periodic heartbeats.
- **Stateless JWT Security:** Fine-grained cryptographic authentication ensures secure token issuance and role-based access control (RBAC).
- **Domain-Driven Service Decoupling:** Authentication, Expense Recording, Category Master Data, and Financial Reporting operate as independent deployable services with their own bounded database contexts.
- **Inter-Service Reactive Communication:** The Report Service dynamically communicates with the Expense Service using Spring WebClient and Eureka discovery to aggregate corporate spend metrics without shared monolithic code.

### 1.6 Project Objectives
1. **Architectural Decoupling:** Deconstruct corporate financial operations into independently deployable microservices.
2. **Secure Access Management:** Implement end-to-end stateless JWT security with BCrypt password hashing.
3. **Automated Expense Lifecycle:** Provide complete CRUD operations for category management, expense tracking, and financial report generation.
4. **Dynamic Discovery & Resilient Routing:** Eliminate hardcoded IP addresses through Eureka service discovery and Spring Cloud Gateway routing.
5. **Real-Time Financial Intelligence:** Enable the Report Service to compute expense analytics and budget breakdowns on-demand via reactive inter-service communication.

---

### 1.7 Functional Requirements (FR)

| Requirement ID | Module / Service | Description |
| :--- | :--- | :--- |
| **FR-01** | Auth Service | System must allow new corporate users to register securely with a username and password. |
| **FR-02** | Auth Service | System must authenticate users via BCrypt password verification and issue a signed, tamper-proof JWT access token. |
| **FR-03** | API Gateway | API Gateway must validate and route incoming HTTP requests to target microservices based on URL path prefixes (`/auth/**`, `/categories/**`, `/expenses/**`, `/reports/**`). |
| **FR-04** | Eureka Server | Eureka Server must maintain a dynamic registry of all active microservice instances and evict unhealthy instances after heartbeat lease expiration. |
| **FR-05** | Category Service | System must provide CRUD endpoints to create, view, update, and delete corporate expense categories (e.g., Travel, Software, Meals). |
| **FR-06** | Category Service | System must enforce uniqueness on category names to prevent duplicate classifications. |
| **FR-07** | Expense Service | System must allow authenticated employees to create new expense claims with amount, description, category, and date. |
| **FR-08** | Expense Service | System must allow querying the full list of expense records or individual expenses by unique ID. |
| **FR-09** | Expense Service | System must support updating existing expense entries and deleting draft or invalid claims. |
| **FR-10** | Report Service | System must store, retrieve, and delete historical financial summary reports. |
| **FR-11** | Report Service | System must dynamically query the Expense Service via reactive WebClient to fetch live expense claims. |
| **FR-12** | Report Service | System must aggregate total spend and category-wise distributions to produce an on-demand analytics report snapshot (`/reports/analytics`). |

---

### 1.8 Non-Functional Requirements (NFR)

| Requirement ID | Category | Specification |
| :--- | :--- | :--- |
| **NFR-01** | **Security** | Passwords must never be stored in plaintext; all credentials must be salted and hashed using BCrypt. JWT tokens must be signed using HMAC-SHA256 (`Keys.hmacShaKeyFor`). |
| **NFR-02** | **Performance** | API Gateway routing overhead must be under 30ms. Database CRUD queries must execute within 100ms. |
| **NFR-03** | **Availability** | Microservices must be stateless, allowing multiple replicas to run behind the Eureka load balancer for high availability (99.9% uptime). |
| **NFR-04** | **Scalability** | Each microservice must scale independently based on load (e.g., scaling Expense Service during end-of-month peak without scaling Auth Service). |
| **NFR-05** | **Maintainability** | Clean separation of concerns adhering to Single Responsibility Principle (SRP) with independent Maven builds. |
| **NFR-06** | **Fault Tolerance** | Inter-service calls from Report Service to Expense Service must handle timeouts gracefully without crashing the reporting engine. |
| **NFR-07** | **Data Integrity** | PostgreSQL database tables must enforce primary keys, foreign constraints, not-null constraints, and unique indices. |
| **NFR-08** | **Interoperability** | Standard RESTful JSON APIs complying with HTTP specifications (GET, POST, PUT, DELETE) and standard HTTP status codes (200, 201, 400, 401, 403, 404, 500). |

---

### 1.9 User Roles and Responsibilities

1. **Corporate Employee:**
   - Registers for a portal account.
   - Logs in to obtain a JWT token.
   - Creates and manages expense claims (amount, date, description, category).
   - Views personal expense history.

2. **Finance Manager / Department Lead:**
   - Defines and maintains corporate expense categories (Travel, Hardware, Software, Meals).
   - Queries organization-wide expense lists.
   - Generates consolidated expense reports and category breakdowns via Report Service.

3. **System Administrator:**
   - Monitors cluster health via Netflix Eureka Server dashboard (`http://localhost:8761`).
   - Manages gateway routing rules and service discovery health.

---

### 1.10 Use Cases and Use Case Specifications

```mermaid
usecaseDiagram
    actor "Corporate Employee" as Emp
    actor "Finance Manager" as Fin
    actor "System Admin" as Admin

    package "SpendWise System Boundary" {
        usecase "UC-01: Register Account" as UC1
        usecase "UC-02: User Login & Get JWT" as UC2
        usecase "UC-03: Manage Expense Categories (CRUD)" as UC3
        usecase "UC-04: Submit & Track Expenses (CRUD)" as UC4
        usecase "UC-05: Generate Live Expense Analytics" as UC5
        usecase "UC-06: Monitor Cluster via Eureka" as UC6
    }

    Emp --> UC1
    Emp --> UC2
    Emp --> UC4

    Fin --> UC2
    Fin --> UC3
    Fin --> UC4
    Fin --> UC5

    Admin --> UC2
    Admin --> UC6
```

#### Detailed Use Case Table:
| Use Case ID | Name | Actor | Pre-conditions | Main Flow | Post-conditions |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UC-01** | Register User | Employee | Valid unique username | 1. User submits username & password.<br>2. Auth Service hashes password.<br>3. Saves user to PostgreSQL. | New user created in `users` table. |
| **UC-02** | Login & JWT | All Users | Registered account | 1. Submits credentials to `/auth/login`.<br>2. AuthManager verifies password.<br>3. JwtService generates signed token. | JWT token returned to client. |
| **UC-03** | Manage Categories | Finance Manager | Authenticated (JWT) | 1. Submits category name to `/categories`.<br>2. CategoryService verifies uniqueness.<br>3. Category saved to DB. | Category available for expense tag. |
| **UC-04** | Record Expense | Employee | Authenticated (JWT) | 1. Submits expense payload to `/expenses`.<br>2. ExpenseService validates fields.<br>3. Persists record to DB. | Expense saved with unique ID. |
| **UC-05** | Generate Analytics | Finance Manager | Authenticated (JWT) | 1. Calls `/reports/analytics`.<br>2. ReportService calls ExpenseService via WebClient.<br>3. Calculates total spend & breakdown.<br>4. Saves snapshot to `reports` table. | Detailed financial analytics returned. |
| **UC-06** | Monitor Discovery | Admin | Eureka Server up | 1. Admin accesses `http://localhost:8761`.<br>2. Views registered microservices & status. | Cluster health verified in real-time. |

---

### 1.11 System Scope
* **In-Scope:**
  - Microservices architecture (Auth, Expense, Category, Report, Gateway, Eureka).
  - PostgreSQL persistent storage via Spring Data JPA.
  - Stateless JWT token generation and validation filters across services.
  - CRUD operations for Categories, Expenses, and Reports.
  - Inter-service communication using Spring WebClient.
  - API Gateway unified reverse proxy routing.
* **Out-of-Scope (Future Enhancements):**
  - OCR optical character recognition for automatic physical paper receipt scanning.
  - External banking payment gateway disbursement.
  - Multi-currency live forex conversion API integration.

---

### 1.12 Software and Hardware Requirements

#### Software Requirements:
* **Operating System:** Windows 10 / 11, macOS, or Linux
* **Programming Language:** Java 17 (OpenJDK / Oracle JDK)
* **Framework:** Spring Boot 4.0.8 / Spring Boot 3.x
* **Cloud & Microservices:** Spring Cloud Gateway 2025.1.2, Netflix Eureka Server, Spring Cloud LoadBalancer
* **Security:** Spring Security 6.x, JJWT 0.13.0 (Java JWT library)
* **Database & ORM:** PostgreSQL 17, Spring Data JPA / Hibernate
* **Build Tool:** Apache Maven 3.9+ / Maven Wrapper (`mvnw.cmd`)
* **API Testing:** Postman Desktop App v11+
* **IDE / Editor:** Visual Studio Code (with Spring Boot Extension Pack) or IntelliJ IDEA

#### Hardware Requirements:
* **Processor:** Intel Core i5 / AMD Ryzen 5 or higher
* **RAM:** Minimum 8 GB (16 GB Recommended for running 6 concurrent Spring Boot services)
* **Disk Space:** 5 GB free SSD storage
* **Network:** Localhost TCP loopback network (Ports: 8080, 8081, 8082, 8083, 8084, 8761, 5432)

---

### 1.13 System Workflow

```mermaid
sequenceDiagram
    autonumber
    actor Client as Client / Postman
    participant Gateway as API Gateway (8080)
    participant Eureka as Eureka Registry (8761)
    participant Auth as Auth Service (8081)
    participant Expense as Expense Service (8082)
    participant Report as Report Service (8084)
    participant DB as PostgreSQL Database

    Note over Gateway,Report: Step 1: Bootstrapping & Discovery
    Auth->>Eureka: Register instance (AUTHSERVICE:8081)
    Expense->>Eureka: Register instance (EXPENSESERVICE:8082)
    Report->>Eureka: Register instance (REPORTSERVICE:8084)
    Gateway->>Eureka: Fetch Service Registry

    Note over Client,Auth: Step 2: Authentication
    Client->>Gateway: POST /auth/login {user, pass}
    Gateway->>Auth: Route to lb://AUTHSERVICE/auth/login
    Auth->>DB: Verify BCrypt password
    Auth-->>Client: Return signed JWT Token

    Note over Client,Expense: Step 3: Expense Submission
    Client->>Gateway: POST /expenses {amount, desc, cat} + Bearer JWT
    Gateway->>Expense: Route to lb://EXPENSESERVICE/expenses
    Expense->>Expense: Validate JWT Signature
    Expense->>DB: INSERT INTO expenses
    Expense-->>Client: 200 OK (Saved Expense)

    Note over Client,Report: Step 4: Inter-Service Financial Analytics
    Client->>Gateway: GET /reports/analytics + Bearer JWT
    Gateway->>Report: Route to lb://REPORTSERVICE/reports/analytics
    Report->>Expense: GET /expenses (via WebClient & Bearer token)
    Expense-->>Report: Return List<Expense>
    Report->>Report: Compute Total Amount, Count & Category Breakdown
    Report->>DB: INSERT INTO reports (Snapshot)
    Report-->>Client: Return Financial Analytics JSON
```

### 1.14 Expected Outcomes
1. A zero-coupling microservice system with 6 distinct runnable Spring Boot modules.
2. Verified service registration in Netflix Eureka with automatic health monitoring.
3. Centralized API Gateway routing eliminating direct exposure of microservice ports.
4. Cryptographically secured API endpoints rejecting unauthorized or malformed requests.
5. Real-time aggregated financial intelligence through verified inter-service communication.

---

## SECTION 2: MICROSERVICE IDENTIFICATION & SERVICE DISCOVERY (10 MARKS)

### 2.1 Microservice Identification and Responsibilities

| Microservice | Port | Spring Application Name | Bounded Context & Responsibilities |
| :--- | :---: | :--- | :--- |
| **Eureka Server** | `8761` | `eurekaserver` | **Service Registry & Heartbeat Engine:** Maintains active catalog of all running microservices. Enables dynamic host/port lookup and client-side load balancing. |
| **API Gateway** | `8080` | `apigateway` | **Single Entrypoint & Reverse Proxy:** Inspects incoming client requests and routes them to upstream microservices using dynamic `lb://` discovery. Shields internal infrastructure. |
| **Auth Service** | `8081` | `authservice` | **Identity & Access Management (IAM):** Handles user registration, BCrypt password hashing, credential verification, and signed JWT access token issuance. |
| **Expense Service** | `8082` | `expenseservice` | **Core Expense Operations:** Manages employee expense claims (Amount, Date, Category, Description, Username). Enforces full CRUD persistence and JWT token validation. |
| **Category Service** | `8083` | `categoryservice` | **Financial Taxonomy Master Data:** Manages standardized corporate expense categories. Ensures category uniqueness and provides CRUD endpoints for financial managers. |
| **Report Service** | `8084` | `reportservice` | **Financial Intelligence & Analytics Engine:** Communicates with Expense Service via Spring WebClient to aggregate expenditures, calculate variance, and persist reporting snapshots. |

---

### 2.2 Service-to-Service Communication Deep Dive
SpendWise implements the **API Composition & Inter-Service Collaboration Pattern**:
- **Problem:** The Report Service needs live expense data to compute organizational burn rates and category breakdowns, but storing duplicate expense records inside the Report database would violate microservice database autonomy (Database-per-Service pattern).
- **Solution:** The Report Service utilizes a reactive **Spring WebClient** bean configured in `WebClientConfig.java`. When a client requests `/reports/analytics`, `ExpenseClient.java` executes an authenticated HTTP `GET` request directly to the Expense Service (`http://localhost:8082/expenses`), propagating the client's Bearer JWT token in the `Authorization` header.
- **Aggregation Logic:** The Report Service receives the reactive stream of expenses, calculates total expenditure (`sum(amount)`), total claim count (`count()`), and builds a dynamic category distribution map (`categoryBreakdown`), subsequently persisting a historical audit snapshot into the `reports` table.

---

### 2.3 System Architecture Diagram

```mermaid
flowchart TD
    subgraph Clients["External Clients"]
        Postman["Postman API Client"]
        Browser["Web Browser / Client UI"]
    end

    subgraph Edge["Edge Infrastructure"]
        Gateway["Spring Cloud API Gateway\nPort: 8080\nReverse Proxy & Route Predicates"]
        Eureka["Netflix Eureka Server\nPort: 8761\nDynamic Service Registry & Discovery"]
    end

    subgraph CoreServices["Domain Microservices (Spring Boot)"]
        AuthSvc["Auth Service\nPort: 8081\nJWT & BCrypt Hashing"]
        ExpSvc["Expense Service\nPort: 8082\nExpense CRUD Engine"]
        CatSvc["Category Service\nPort: 8083\nCategory Master Data"]
        RepSvc["Report Service\nPort: 8084\nAnalytics & Composition"]
    end

    subgraph Database["Relational Persistence Layer"]
        PG[("PostgreSQL Database\nPort: 5432\nDatabase: spendwise\nTables: users, expenses, categories, reports")]
    end

    %% Client traffic
    Postman -->|HTTP Requests| Gateway
    Browser -->|HTTP Requests| Gateway

    %% Discovery
    AuthSvc -.->|Heartbeat Registration| Eureka
    ExpSvc -.->|Heartbeat Registration| Eureka
    CatSvc -.->|Heartbeat Registration| Eureka
    RepSvc -.->|Heartbeat Registration| Eureka
    Gateway -.->|Fetch Registry| Eureka

    %% Gateway Routing
    Gateway -->|Path: /auth/**| AuthSvc
    Gateway -->|Path: /expenses/**| ExpSvc
    Gateway -->|Path: /categories/**| CatSvc
    Gateway -->|Path: /reports/**| RepSvc

    %% Inter-service communication
    RepSvc ==>|WebClient HTTP + JWT| ExpSvc

    %% Database persistence
    AuthSvc -->|Spring Data JPA| PG
    ExpSvc -->|Spring Data JPA| PG
    CatSvc -->|Spring Data JPA| PG
    RepSvc -->|Spring Data JPA| PG

    classDef edge fill:#f39c12,stroke:#d35400,stroke-width:2px,color:#fff;
    classDef svc fill:#2980b9,stroke:#1f618d,stroke-width:2px,color:#fff;
    classDef db fill:#27ae60,stroke:#1e8449,stroke-width:2px,color:#fff;
    classDef client fill:#8e44ad,stroke:#6c3483,stroke-width:2px,color:#fff;

    class Gateway,Eureka edge;
    class AuthSvc,ExpSvc,CatSvc,RepSvc svc;
    class PG db;
    class Postman,Browser client;
```

---

## SECTION 3: API GATEWAY CONFIGURATION & ROUTING (10 MARKS)

### 3.1 Gateway Routing Configuration
The Spring Cloud API Gateway operates on port `8080` and uses Spring Cloud WebFlux with Spring Cloud LoadBalancer. Below is the verified, production-ready routing specification in `application.properties`:

```properties
spring.application.name=apigateway
server.port=8080

# Netflix Eureka Discovery Configuration
eureka.client.service-url.defaultZone=http://localhost:8761/eureka
eureka.client.register-with-eureka=true
eureka.client.fetch-registry=true

# Route 0: Auth Service (Registration, Login, Token Generation)
spring.cloud.gateway.server.webflux.routes[0].id=authservice
spring.cloud.gateway.server.webflux.routes[0].uri=lb://AUTHSERVICE
spring.cloud.gateway.server.webflux.routes[0].predicates[0]=Path=/auth/**

# Route 1: Expense Service (Expense CRUD Operations)
spring.cloud.gateway.server.webflux.routes[1].id=expenseservice
spring.cloud.gateway.server.webflux.routes[1].uri=lb://EXPENSESERVICE
spring.cloud.gateway.server.webflux.routes[1].predicates[0]=Path=/expenses/**

# Route 2: Category Service (Category Master Data)
spring.cloud.gateway.server.webflux.routes[2].id=categoryservice
spring.cloud.gateway.server.webflux.routes[2].uri=lb://CATEGORYSERVICE
spring.cloud.gateway.server.webflux.routes[2].predicates[0]=Path=/categories/**

# Route 3: Report Service (Reports & Inter-Service Analytics)
spring.cloud.gateway.server.webflux.routes[3].id=reportservice
spring.cloud.gateway.server.webflux.routes[3].uri=lb://REPORTSERVICE
spring.cloud.gateway.server.webflux.routes[3].predicates[0]=Path=/reports/**
```

### 3.2 Security and Routing Considerations
1. **Dynamic Service Discovery (`lb://`):**
   Using `lb://<SERVICE_NAME>` allows the gateway to resolve target IP addresses and ports dynamically from Eureka. If multiple instances of `EXPENSESERVICE` run, the gateway distributes traffic across them seamlessly.
2. **Elimination of Hardcoded LAN IPs:**
   Previously, the category service route contained `http://10.52.29.164:8083`, which failed outside that specific local network. Updating to `lb://CATEGORYSERVICE` guarantees 100% portability.
3. **Transparent JWT Token Pass-Through:**
   Spring Cloud Gateway automatically forwards the HTTP `Authorization: Bearer <token>` header downstream to `expenseservice`, `categoryservice`, and `reportservice`, where the respective `JwtAuthenticationFilter` validates the signature and authorizes the request.
4. **Public vs. Protected Endpoints:**
   - `/auth/register` and `/auth/login` are completely public (permitAll).
   - `/categories/**`, `/expenses/**`, and `/reports/**` strictly enforce valid Bearer JWT tokens.

---

### 3.3 Postman Testing Guide & Verification Table

To test all routes through the single entrypoint **`http://localhost:8080`**:

| # | Request Name | Method | Exact URL | Headers | Sample Body | Expected Status |
| :-: | :--- | :---: | :--- | :--- | :--- | :-: |
| **1** | Register User | `POST` | `http://localhost:8080/auth/register` | `Content-Type: application/json` | `{"username":"sriroop","password":"SpendWise@2026"}` | `200 OK` |
| **2** | Login User | `POST` | `http://localhost:8080/auth/login` | `Content-Type: application/json` | `{"username":"sriroop","password":"SpendWise@2026"}` | `200 OK` *(Returns JWT string)* |
| **3** | Create Category | `POST` | `http://localhost:8080/categories` | `Content-Type: application/json`<br>`Authorization: Bearer <TOKEN>` | `{"name":"Cloud & DevOps Subscriptions"}` | `200 OK` |
| **4** | List Categories | `GET` | `http://localhost:8080/categories` | `Authorization: Bearer <TOKEN>` | None | `200 OK` |
| **5** | Create Expense | `POST` | `http://localhost:8080/expenses` | `Content-Type: application/json`<br>`Authorization: Bearer <TOKEN>` | `{"username":"sriroop","amount":3450.0,"description":"AWS Cluster Q1","category":"Cloud & DevOps Subscriptions","date":"2026-11-28"}` | `200 OK` |
| **6** | List Expenses | `GET` | `http://localhost:8080/expenses` | `Authorization: Bearer <TOKEN>` | None | `200 OK` |
| **7** | Update Expense | `PUT` | `http://localhost:8080/expenses/1` | `Content-Type: application/json`<br>`Authorization: Bearer <TOKEN>` | `{"username":"sriroop","amount":3800.0,"description":"AWS + Datadog Q1","category":"Cloud & DevOps Subscriptions","date":"2026-11-28"}` | `200 OK` |
| **8** | Delete Expense | `DELETE`| `http://localhost:8080/expenses/1` | `Authorization: Bearer <TOKEN>` | None | `200 OK` |
| **9** | **Inter-Service Analytics** | `GET` | `http://localhost:8080/reports/analytics` | `Authorization: Bearer <TOKEN>` | None | `200 OK` *(Returns aggregated total & category breakdown)* |
| **10**| List Reports | `GET` | `http://localhost:8080/reports` | `Authorization: Bearer <TOKEN>` | None | `200 OK` |

---

## SECTION 4: STEP-BY-STEP PROJECT EXECUTION GUIDE

### Step 1: Ensure PostgreSQL is Running
Open pgAdmin 4 or Command Prompt and ensure your `spendwise` database exists on `localhost:5432`.
```sql
CREATE DATABASE spendwise;
```

### Step 2: Start All Microservices in Correct Dependency Order

Open 6 terminal windows in VS Code (or double-click `scripts\start-all-spring-services.bat`):

1. **Terminal 1 — Eureka Server (Port 8761):**
   ```cmd
   cd "D:\review 2 soa\PS033\eurekaserver"
   .\mvnw.cmd spring-boot:run
   ```
   *Verify in browser:* `http://localhost:8761` (Spring Cloud Eureka Dashboard will load).

2. **Terminal 2 — Auth Service (Port 8081):**
   ```cmd
   cd "D:\review 2 soa\PS033\authservice"
   .\mvnw.cmd spring-boot:run
   ```

3. **Terminal 3 — Category Service (Port 8083):**
   ```cmd
   cd "D:\review 2 soa\PS033\categoryservice"
   .\mvnw.cmd spring-boot:run
   ```

4. **Terminal 4 — Expense Service (Port 8082):**
   ```cmd
   cd "D:\review 2 soa\PS033\expenseservice"
   .\mvnw.cmd spring-boot:run
   ```

5. **Terminal 5 — Report Service (Port 8084):**
   ```cmd
   cd "D:\review 2 soa\PS033\reportservice"
   .\mvnw.cmd spring-boot:run
   ```

6. **Terminal 6 — API Gateway (Port 8080):**
   ```cmd
   cd "D:\review 2 soa\PS033\apigateway"
   .\mvnw.cmd spring-boot:run
   ```

### Step 3: Verify Registration on Eureka Dashboard
Refresh `http://localhost:8761`. You will see all 5 microservices registered under **Instances currently registered with Eureka**:
* `APIGATEWAY`
* `AUTHSERVICE`
* `CATEGORYSERVICE`
* `EXPENSESERVICE`
* `REPORTSERVICE`

### Step 4: Import Postman Collection
Import [`postman/SpendWise_PS033_SpringCloud.postman_collection.json`](file:///d:/review%202%20soa/postman/SpendWise_PS033_SpringCloud.postman_collection.json) into Postman:
1. Run **Register New User**.
2. Run **Login**: The JWT token will automatically be saved into the `token` variable.
3. Run Category, Expense, and Report requests!
