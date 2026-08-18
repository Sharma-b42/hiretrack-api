# HireTrack: Placement Tracking and Interview Scheduling API

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3+-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)
[![Security](https://img.shields.io/badge/Spring%20Security-JWT-red.svg)](https://jwt.io/)

A multi-tier Spring Boot backend engineered to manage campus placement pipelines, prevent interview schedule collisions via interval scheduling algorithms, and aggregate pipeline analytics in real time.

---

## Core Technical Implementations

* **Interval Overlap Conflict Detector:** Evaluates overlapping time windows across scheduled assessments using the interval overlap condition to prevent double-booking.
* **In-Memory Prefix Trie Search Engine:** Provides $O(L)$ autocomplete search across registered company names and interview topics without database full-table scans.
* **Pipeline Analytics Engine:** Aggregates stage conversion funnels, interview clearance rates, and salary metrics using the Java 8+ Streams API (`groupingBy`, `DoubleSummaryStatistics`) in linear runtime.
* **Stateless JWT Security:** Implements Spring Security 6 filter chains with custom Bearer token validation and BCrypt password hashing.
* **Relational Persistence Layer:** PostgreSQL schema containing 5 JPA entities with cascading constraints, unique indexes, and DTO layer encapsulation.

---

## System Architecture

```text
[ Client / Browser / Postman ]
               │
               ▼  (HTTP / JSON)
    [ Swagger UI Dashboard ]
               │
               ▼
   [ Spring Security + JWT Filter ] ── (Stateless Bearer Validation)
               │
    [ Controller Layer (@RestController) ] ── (DTO Input Validation)
               │
    [ Service Layer (Business Logic & DSA Engines) ]
        ├── Interval Scheduling Conflict Detector
        ├── In-Memory Prefix Trie Autocomplete
        └── Streams Analytics Aggregator
               │
    [ Repository Layer (Spring Data JPA) ]
               │
        [ PostgreSQL Database ]
```

---

## Database Schema and Entity Relationships

```text
hiretrack_db (PostgreSQL)
 ├── users (PK: id, UNIQUE: email)
 ├── companies (PK: id, UNIQUE: name)
 ├── applications (PK: id, FK: company_id)
 ├── interview_rounds (PK: id, FK: application_id)
 └── interview_questions (PK: id, FK: round_id)
```

---

## REST API Reference

### Authentication (`/api/v1/auth`)
| HTTP Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Register new user account and generate JWT |
| `POST` | `/api/v1/auth/login` | Authenticate credentials and return JWT |

### Companies (`/api/v1/companies`)
| HTTP Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/companies` | Register company and index in prefix trie |
| `GET` | `/api/v1/companies` | Retrieve all registered companies |
| `GET` | `/api/v1/companies/{id}` | Retrieve company by ID |

### Applications (`/api/v1/applications`)
| HTTP Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/applications` | Create job application entry |
| `GET` | `/api/v1/applications` | Retrieve all applications |
| `GET` | `/api/v1/applications/high-paying` | Filter applications by minimum CTC threshold |
| `PATCH`| `/api/v1/applications/{id}/status` | Update application status in the pipeline |

### Interviews and Scheduling (`/api/v1/interviews`)
| HTTP Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/interviews` | Schedule round with collision check enforcement |
| `GET` | `/api/v1/interviews/check-conflict` | Query interval availability for a given time window |
| `GET` | `/api/v1/interviews/application/{id}` | List all interview rounds for an application |

### Search and Analytics (`/api/v1`)
| HTTP Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/search/companies?query={q}` | Prefix search on indexed company names |
| `GET` | `/api/v1/search/topics?query={q}` | Prefix search on DSA topics |
| `GET` | `/api/v1/analytics/summary` | Aggregate conversion rates and CTC statistics |

---

## Local Setup and Installation

### Prerequisites
* Java JDK 21+
* PostgreSQL 15+
* Maven 3.8+

### Setup Steps
1. Clone the repository:
   ```bash
   git clone [https://github.com/Sharma-b42/hiretrack-api.git](https://github.com/Sharma-b42/hiretrack-api.git)
   cd hiretrack-api
   ```
2. Configure database credentials in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/hiretrack_db
   spring.datasource.username=postgres
   spring.datasource.password=YOUR_PASSWORD
   ```
3. Build and execute:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Access the interactive API interface at:
   `http://localhost:8080/swagger-ui/index.html`

# Live Deployment
- **Interactive Swagger UI:** [Live API Testing Dashboard](https://hiretrack-api-zpt1.onrender.com/swagger-ui/index.html)
- **Base URL:** `https://hiretrack-api-zpt1.onrender.com`
- **Database:** Neon Cloud Serverless PostgreSQL (AWS US-East)
